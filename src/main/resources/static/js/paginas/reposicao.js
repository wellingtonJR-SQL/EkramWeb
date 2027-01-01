'use strict';

const formReposicao = document.getElementById('form-reposicao');
const erroReposicao = document.getElementById('erro-reposicao');
const gruposReposicao = document.getElementById('grupos');
let listaDeCompras = [];
let pedidoAtual = 0;

/** Lê os dois campos. Devolve null e mostra a mensagem se algum valor não servir. */
function lerNiveis() {
  const { minimo, desejado } = formReposicao.elements;
  let mensagem = '';
  let niveis = null;
  try {
    niveis = {
      minimo: ConversorNumerico.paraInteiro(minimo.value),
      desejado: ConversorNumerico.paraInteiro(desejado.value)
    };
    if (niveis.minimo < 0) {
      mensagem = 'Estoque mínimo não pode ser negativo.';
    } else if (niveis.desejado <= niveis.minimo) {
      mensagem = 'O estoque desejado deve ser maior que o mínimo.';
    }
  } catch (erro) {
    mensagem = erro.message;
  }
  erroReposicao.textContent = mensagem;
  erroReposicao.hidden = mensagem === '';
  return mensagem === '' ? niveis : null;
}

/** Os grupos sem fornecedor chegam com razaoSocial nula. */
function contatoDoFornecedor(grupo) {
  if (!grupo.razaoSocial) {
    return 'Ligue estes produtos a um fornecedor no cadastro de produtos.';
  }
  const contatos = [Formatador.telefone(grupo.telefone), grupo.email].filter(Boolean);
  return contatos.length > 0 ? contatos.join(' ou ') : 'Fornecedor sem telefone nem e-mail cadastrado.';
}

function desenharGrupo(grupo, minimo) {
  const celula = (rotulo, conteudo, classe) => criar('td', { class: classe ?? null, 'data-rotulo': rotulo }, conteudo);
  return criar('section', { class: 'grupo' },
    criar('h2', {}, grupo.nomeFantasia || grupo.razaoSocial || 'Sem fornecedor'),
    criar('p', { class: 'grupo-contato' }, contatoDoFornecedor(grupo)),
    criar('table', { class: 'tabela' },
      criar('thead', {}, criar('tr', {},
        criar('th', { scope: 'col' }, 'Produto'),
        criar('th', { scope: 'col' }, 'Estoque atual'),
        criar('th', { scope: 'col', class: 'coluna-numero' }, 'Comprar'),
        criar('th', { scope: 'col', class: 'coluna-numero' }, 'Custo estimado'))),
      criar('tbody', {}, ...grupo.itens.map(item => criar('tr', {},
        celula('Produto', item.nome, 'coluna-principal'),
        celula('Estoque atual', Interface.reguaDeEstoque(item.quantidade, minimo)),
        celula('Comprar', Formatador.contagem(item.comprar, 'unidade', 'unidades'), 'coluna-numero coluna-destaque'),
        celula('Custo estimado', Formatador.moeda(item.custo), 'coluna-numero')))),
      criar('tfoot', {}, criar('tr', {},
        criar('th', { scope: 'row', colspan: '3' }, grupo.razaoSocial ? 'Total do fornecedor' : 'Total'),
        criar('td', { class: 'coluna-numero' }, Formatador.moeda(grupo.total))))));
}

async function atualizarReposicao() {
  const niveis = lerNiveis();
  if (!niveis) {
    return;
  }
  const pedido = ++pedidoAtual;
  const lista = await Api.pedir('GET', `api/reposicao?${new URLSearchParams(niveis)}`);
  if (pedido !== pedidoAtual) {
    return; // os níveis mudaram de novo enquanto o servidor respondia
  }
  listaDeCompras = lista.grupos;

  gruposReposicao.replaceChildren(...lista.grupos.map(g => desenharGrupo(g, niveis.minimo)));
  document.getElementById('resumo-reposicao').textContent = lista.quantidadeProdutos === 0
    ? `Nenhum produto com ${niveis.minimo} unidades ou menos. Não há o que comprar agora.`
    : `${Formatador.contagem(lista.quantidadeProdutos, 'produto', 'produtos')} com ${niveis.minimo} unidades ou menos. `
      + `Custo estimado da compra: ${Formatador.moeda(lista.custoTotal)}.`;
  for (const botao of document.querySelectorAll('.acoes-lista button')) {
    botao.disabled = lista.quantidadeProdutos === 0;
  }
}

formReposicao.addEventListener('input', () => atualizarReposicao().catch(Interface.falha));
formReposicao.addEventListener('submit', evento => evento.preventDefault());

document.getElementById('imprimir').addEventListener('click', Interface.imprimir);
document.getElementById('baixar-csv').addEventListener('click', () => {
  const linhas = listaDeCompras.flatMap(grupo => grupo.itens.map(item => [
    grupo.razaoSocial ?? 'Sem fornecedor',
    Formatador.telefone(grupo.telefone),
    item.nome, item.quantidade, item.comprar, Formatador.valor(item.valor), Formatador.valor(item.custo)
  ]));
  Interface.baixarCsv('ekram-lista-de-compras.csv', [
    ['Fornecedor', 'Telefone', 'Produto', 'Estoque atual', 'Comprar', 'Valor unitário (R$)', 'Custo estimado (R$)'],
    ...linhas
  ]);
});

aoIniciar(atualizarReposicao);

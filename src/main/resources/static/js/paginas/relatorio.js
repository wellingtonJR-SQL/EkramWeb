'use strict';

const filtros = document.getElementById('form-relatorio').elements;
let relatorio = null;
let pedidoAtual = 0;

const percentual = (parte, total) => (total === 0 ? 0 : parte / total * 100);
const textoPercentual = valor => `${valor.toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 1 })}%`;

/** Barras horizontais; cada uma mostra o valor e a participação no total. */
function desenharBarras(idLista, grupos, total) {
  const maior = Math.max(...grupos.map(g => g.valor), 0);
  document.getElementById(idLista).replaceChildren(...grupos.map(({ nome, valor }) => {
    const barra = criar('span', { class: 'barra', 'aria-hidden': 'true' });
    barra.style.width = `${percentual(valor, maior)}%`;
    return criar('li', {},
      criar('span', { class: 'barra-nome' }, nome),
      criar('span', { class: 'barra-valor' }, `${Formatador.moeda(valor)} (${textoPercentual(percentual(valor, total))})`),
      criar('span', { class: 'barra-trilho' }, barra));
  }));
}

async function atualizarRelatorio() {
  const pedido = ++pedidoAtual;
  const consulta = new URLSearchParams();
  for (const campo of ['categoria', 'fornecedor']) {
    if (filtros[campo].value) {
      consulta.set(campo, filtros[campo].value);
    }
  }
  const resposta = await Api.pedir('GET', `api/relatorio?${consulta}`);
  if (pedido !== pedidoAtual) {
    return; // o filtro mudou de novo enquanto o servidor respondia
  }
  relatorio = resposta;
  const total = relatorio.valorTotal;

  document.getElementById('total-valor').textContent = Formatador.moeda(total);
  document.getElementById('total-itens').textContent =
    `${Formatador.contagem(relatorio.produtos.length, 'produto', 'produtos')}, ${Formatador.contagem(relatorio.unidades, 'unidade', 'unidades')}`;

  desenharBarras('por-categoria', relatorio.porCategoria, total);
  desenharBarras('por-fornecedor', relatorio.porFornecedor, total);

  const celula = (rotulo, conteudo, classe) => criar('td', { class: classe ?? null, 'data-rotulo': rotulo }, conteudo);
  document.querySelector('#tabela-relatorio tbody').replaceChildren(...relatorio.produtos.map(p => {
    const valor = p.valorEmEstoque;
    return criar('tr', {},
      celula('Produto', p.nome, 'coluna-principal'),
      celula('Categoria', p.categoria || '–'),
      celula('Quantidade', Formatador.inteiro(p.quantidade), 'coluna-numero'),
      celula('Valor unitário', Formatador.moeda(p.valor), 'coluna-numero'),
      celula('Valor em estoque', Formatador.moeda(valor), 'coluna-numero coluna-destaque'),
      celula('Do total', textoPercentual(percentual(valor, total)), 'coluna-numero'));
  }));

  const vazio = relatorio.produtos.length === 0;
  document.getElementById('conteudo-relatorio').hidden = vazio;
  document.getElementById('relatorio-vazio').hidden = !vazio;
  document.getElementById('imprimir').disabled = vazio;
  document.getElementById('baixar-csv').disabled = vazio;
}

const mudarFiltro = () => atualizarRelatorio().catch(Interface.falha);
filtros.categoria.addEventListener('change', mudarFiltro);
filtros.fornecedor.addEventListener('change', mudarFiltro);
document.getElementById('imprimir').addEventListener('click', Interface.imprimir);
document.getElementById('baixar-csv').addEventListener('click', () => {
  Interface.baixarCsv('ekram-relatorio-de-estoque.csv', [
    ['Produto', 'Categoria', 'Fornecedor', 'Quantidade', 'Valor unitário (R$)', 'Valor em estoque (R$)'],
    ...relatorio.produtos.map(p => [p.nome, p.categoria, p.fornecedor, p.quantidade,
      Formatador.valor(p.valor), Formatador.valor(p.valorEmEstoque)])
  ]);
});

aoIniciar(async () => {
  await atualizarRelatorio();
  Interface.preencherOpcoes(filtros.categoria, relatorio.categorias.map(c => [c, c]));
  Interface.preencherOpcoes(filtros.fornecedor, [
    ...relatorio.fornecedores.map(f => [f.id, f.nome]),
    [0, 'Sem fornecedor']
  ]);
});

'use strict';

const LIMITE_LISTA_REPOR = 6;

/** Escreve o texto só se o elemento existir (ele some quando o perfil não tem acesso). */
function escrever(id, texto) {
  const elemento = document.getElementById(id);
  if (elemento) {
    elemento.textContent = texto;
  }
}

function mostrarReposicao(paraRepor, minimo) {
  const secao = document.getElementById('repor');
  if (!secao) {
    return;
  }
  escrever('repor-titulo', paraRepor.length === 0
    ? 'Nenhum produto para repor'
    : `${Formatador.contagem(paraRepor.length, 'produto', 'produtos')} para repor`);
  escrever('repor-texto', paraRepor.length === 0
    ? `Todos os produtos têm mais de ${minimo} unidades em estoque.`
    : `O estoque chegou a ${minimo} unidades ou menos.`);

  document.getElementById('repor-lista').replaceChildren(
    ...paraRepor.slice(0, LIMITE_LISTA_REPOR).map(p => criar('li', {},
      criar('span', { class: 'repor-nome' }, p.nome),
      Interface.reguaDeEstoque(p.quantidade, minimo))));

  const restantes = paraRepor.length - LIMITE_LISTA_REPOR;
  escrever('repor-restantes', restantes > 0 ? `Mais ${Formatador.contagem(restantes, 'produto', 'produtos')} na lista completa.` : '');
  document.getElementById('repor-link').hidden = paraRepor.length === 0;
}

aoIniciar(async () => {
  // o servidor manda nulo no que o perfil não pode ver (e o elemento já saiu da página)
  const painel = await Api.pedir('GET', 'api/painel');
  escrever('total-clientes', Formatador.inteiro(painel.clientes));
  escrever('total-fornecedores', Formatador.inteiro(painel.fornecedores));
  escrever('total-produtos', Formatador.inteiro(painel.produtos));
  escrever('valor-estoque', Formatador.moeda(painel.valorEstoque));
  mostrarReposicao(painel.paraRepor ?? [], painel.estoqueMinimo);
});

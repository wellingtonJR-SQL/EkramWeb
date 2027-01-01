'use strict';

aoIniciar(async () => {
  await Promise.all([Servicos.produtos.carregar(), Servicos.fornecedores.carregar()]);

  const formProduto = document.querySelector('form.cadastro');

  Interface.preencherOpcoes(document.getElementById('idFornecedor'),
    Servicos.fornecedores.listarTodos().map(f => [f.id, f.nomeFantasia || f.razaoSocial]));
  Interface.preencherOpcoes(document.getElementById('categorias'),
    Servicos.produtos.listarCategorias().map(c => [c, c]));

  iniciarPaginaDeCadastro({
    servico: Servicos.produtos,
    lista: 'produtos.html',
    nomeTipo: 'Produto',
    tituloAlterar: 'Alterar produto',
    mensagem: (p, alterado) => `Produto ${p.nome} ${alterado ? 'alterado' : 'cadastrado'}.`,
    paraCampos: p => ({
      ...p,
      valor: Formatador.valor(p.valor),
      pesoBruto: Formatador.medida(p.pesoBruto),
      pesoLiquido: Formatador.medida(p.pesoLiquido),
      largura: Formatador.medida(p.largura),
      altura: Formatador.medida(p.altura)
    })
  });

  /** Mostra o valor em estoque e a régua enquanto o usuário digita. */
  function atualizarResumoDoEstoque() {
    const { registro, erros } = Servicos.produtos.preparar(Object.fromEntries(new FormData(formProduto)));
    const invalido = erros.some(e => e.campo === 'quantidade' || e.campo === 'valor');
    document.getElementById('resumo-valor').textContent = invalido
      ? '–'
      : Formatador.moeda(CalculadoraEstoque.valorEmEstoque(registro));
    document.getElementById('resumo-regua').replaceChildren(
      invalido ? '–' : Interface.reguaDeEstoque(registro.quantidade));
  }

  formProduto.addEventListener('input', atualizarResumoDoEstoque);
  atualizarResumoDoEstoque();
});

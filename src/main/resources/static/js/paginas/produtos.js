'use strict';

aoIniciar(async () => {
  await Promise.all([Servicos.produtos.carregar(), Servicos.fornecedores.carregar()]);

  const filtroCategoria = document.getElementById('filtro-categoria');
  const filtroRepor = document.getElementById('filtro-repor');
  const fornecedoresPorId = new Map(Servicos.fornecedores.listarTodos().map(f => [f.id, f]));

  function nomeDoFornecedor(produto) {
    const fornecedor = fornecedoresPorId.get(produto.idFornecedor);
    return fornecedor ? fornecedor.nomeFantasia || fornecedor.razaoSocial : '';
  }

  const listaProdutos = new ListaCadastro({
    servico: Servicos.produtos,
    textoBusca: p => `${p.nome} ${p.fabricante} ${p.descricao} ${p.ncm} ${nomeDoFornecedor(p)}`,
    filtro: p => (!filtroCategoria.value || p.categoria === filtroCategoria.value)
      && (!filtroRepor.checked || CalculadoraEstoque.precisaReposicao(p.quantidade, CalculadoraEstoque.ESTOQUE_MINIMO_PADRAO)),
    colunas: [
      {
        conteudo: p => criar('span', {}, p.nome, p.fabricante ? criar('small', {}, p.fabricante) : null),
        ordem: p => p.nome,
        classe: 'coluna-principal'
      },
      { conteudo: p => p.categoria || '–', ordem: p => p.categoria },
      { conteudo: p => nomeDoFornecedor(p) || 'Sem fornecedor', ordem: nomeDoFornecedor },
      { conteudo: p => Interface.reguaDeEstoque(p.quantidade), ordem: p => p.quantidade },
      { conteudo: p => Formatador.moeda(p.valor), ordem: p => p.valor, classe: 'coluna-numero' },
      {
        conteudo: p => Formatador.moeda(CalculadoraEstoque.valorEmEstoque(p)),
        ordem: CalculadoraEstoque.valorEmEstoque,
        classe: 'coluna-numero'
      },
      {
        conteudo: p => ListaCadastro.acoes(p.nome, {
          endereco: `produto-form.html?id=${p.id}`,
          aoExcluir: () => listaProdutos.excluir(p, {
            titulo: 'Excluir produto?',
            texto: `${p.nome}, com ${Formatador.contagem(p.quantidade, 'unidade', 'unidades')} em estoque, será excluído do cadastro. Não é possível desfazer.`,
            mensagem: `Produto ${p.nome} excluído.`
          })
        }),
        classe: 'coluna-acoes'
      }
    ]
  });

  Interface.preencherOpcoes(filtroCategoria, Servicos.produtos.listarCategorias().map(c => [c, c]));
  filtroCategoria.addEventListener('change', () => listaProdutos.mostrar());
  filtroRepor.addEventListener('change', () => listaProdutos.mostrar());

  listaProdutos.mostrar();
});

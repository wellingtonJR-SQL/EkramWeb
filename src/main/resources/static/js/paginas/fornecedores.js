'use strict';

aoIniciar(async () => {
  await Promise.all([Servicos.fornecedores.carregar()]);

  function avisoDeProdutosVinculados(fornecedor) {
    const quantidade = fornecedor.quantidadeProdutos;
    if (quantidade === 0) {
      return 'Nenhum produto está ligado a ele.';
    }
    return quantidade === 1
      ? '1 produto continuará cadastrado, mas sem fornecedor.'
      : `${quantidade} produtos continuarão cadastrados, mas sem fornecedor.`;
  }

  const listaFornecedores = new ListaCadastro({
    servico: Servicos.fornecedores,
    textoBusca: f => `${f.razaoSocial} ${f.nomeFantasia} ${f.cnpj} ${f.email} ${f.telefone} ${f.cidade}`,
    colunas: [
      {
        conteudo: f => criar('span', {}, f.razaoSocial,
          f.nomeFantasia ? criar('small', {}, f.nomeFantasia) : null),
        ordem: f => f.razaoSocial,
        classe: 'coluna-principal'
      },
      { conteudo: f => Formatador.cnpj(f.cnpj), ordem: f => f.cnpj, classe: 'coluna-codigo' },
      { conteudo: f => Formatador.telefone(f.telefone) || '–', ordem: f => f.telefone, classe: 'coluna-codigo' },
      { conteudo: f => f.email || '–', ordem: f => f.email },
      { conteudo: f => [f.cidade, f.uf].filter(Boolean).join('/') || '–', ordem: f => f.cidade },
      {
        conteudo: f => ListaCadastro.acoes(f.razaoSocial, {
          endereco: `fornecedor-form.html?id=${f.id}`,
          aoExcluir: () => listaFornecedores.excluir(f, {
            titulo: 'Excluir fornecedor?',
            texto: `${f.razaoSocial} será excluído do cadastro. ${avisoDeProdutosVinculados(f)} Não é possível desfazer.`,
            mensagem: `Fornecedor ${f.razaoSocial} excluído.`
          })
        }),
        classe: 'coluna-acoes'
      }
    ]
  });

  listaFornecedores.mostrar();
});

'use strict';

aoIniciar(async () => {
  await Promise.all([Servicos.clientes.carregar()]);

  const listaClientes = new ListaCadastro({
    servico: Servicos.clientes,
    textoBusca: c => `${c.nome} ${c.cpf} ${c.email} ${c.telefone} ${c.cidade}`,
    colunas: [
      { conteudo: c => c.nome, ordem: c => c.nome, classe: 'coluna-principal' },
      { conteudo: c => Formatador.cpf(c.cpf), ordem: c => c.cpf, classe: 'coluna-codigo' },
      { conteudo: c => Formatador.telefone(c.telefone) || '–', ordem: c => c.telefone, classe: 'coluna-codigo' },
      { conteudo: c => c.email || '–', ordem: c => c.email },
      { conteudo: c => [c.cidade, c.uf].filter(Boolean).join('/') || '–', ordem: c => c.cidade },
      {
        conteudo: c => ListaCadastro.acoes(c.nome, {
          endereco: `cliente-form.html?id=${c.id}`,
          aoExcluir: () => listaClientes.excluir(c, {
            titulo: 'Excluir cliente?',
            texto: `${c.nome} (CPF ${Formatador.cpf(c.cpf)}) será excluído do cadastro. Não é possível desfazer.`,
            mensagem: `Cliente ${c.nome} excluído.`
          })
        }),
        classe: 'coluna-acoes'
      }
    ]
  });

  listaClientes.mostrar();
});

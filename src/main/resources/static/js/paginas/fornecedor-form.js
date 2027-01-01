'use strict';

aoIniciar(async () => {
  await Promise.all([Servicos.fornecedores.carregar()]);

  Interface.preencherOpcoes(document.getElementById('uf'), Documentos.UFS.map(uf => [uf, uf]));

  iniciarPaginaDeCadastro({
    servico: Servicos.fornecedores,
    lista: 'fornecedores.html',
    nomeTipo: 'Fornecedor',
    tituloAlterar: 'Alterar fornecedor',
    mensagem: (f, alterado) => `Fornecedor ${f.razaoSocial} ${alterado ? 'alterado' : 'cadastrado'}.`
  });

  sugerirUfPeloCep(document.querySelector('form.cadastro'));
});

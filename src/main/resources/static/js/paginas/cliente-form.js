'use strict';

aoIniciar(async () => {
  await Promise.all([Servicos.clientes.carregar()]);

  Interface.preencherOpcoes(document.getElementById('uf'), Documentos.UFS.map(uf => [uf, uf]));

  iniciarPaginaDeCadastro({
    servico: Servicos.clientes,
    lista: 'clientes.html',
    nomeTipo: 'Cliente',
    tituloAlterar: 'Alterar cliente',
    mensagem: (c, alterado) => `Cliente ${c.nome} ${alterado ? 'alterado' : 'cadastrado'}.`
  });

  sugerirUfPeloCep(document.querySelector('form.cadastro'));
});

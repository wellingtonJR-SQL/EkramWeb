'use strict';

aoIniciar(async () => {
  await Promise.all([Servicos.usuarios.carregar()]);

  const janelaUsuario = document.getElementById('janela-usuario');
  const conectado = Sessao.usuario();

  const DESCRICAO_PERFIL = {
    Master: 'Acesso a todo o sistema.',
    Gerente: 'Usuários, clientes, fornecedores e relatório de estoque.',
    Atendente: 'Cadastros de clientes, fornecedores e produtos e lista de reposição.',
    Financeiro: 'O mesmo que o Atendente, mais o relatório de estoque.'
  };

  /** Só um Master pode criar, alterar ou excluir outro Master. */
  function podeAlterar(usuario) {
    return conectado.perfil === 'Master' || usuario.perfil !== 'Master';
  }

  const formularioUsuario = new Formulario(janelaUsuario.querySelector('form'), {
    servico: Servicos.usuarios,
    aoSalvar(usuario) {
      const trocouASenha = janelaUsuario.querySelector('[name=senha]').value !== '';
      janelaUsuario.close();
      if (usuario.id === conectado.id) {
        if (trocouASenha || usuario.perfil !== conectado.perfil) {
          // o servidor encerra a sessão: avisa o motivo na tela de entrada
          sessionStorage.setItem('ekram.entrada', trocouASenha
            ? 'Senha alterada. Entre de novo com a nova senha.'
            : 'Perfil alterado. Entre de novo.');
        }
        location.reload(); // o nome ou o perfil de quem está conectado pode ter mudado
        return;
      }
      listaUsuarios.mostrar();
      Interface.avisar(`Usuário ${usuario.login} salvo.`);
    }
  });

  function abrirJanela(usuario) {
    formularioUsuario.limpar();
    document.getElementById('janela-titulo').textContent = usuario ? 'Alterar usuário' : 'Cadastrar usuário';
    document.getElementById('dica-senha').textContent = usuario
      ? 'Deixe em branco para manter a senha atual.'
      : 'Obrigatória, com pelo menos 8 caracteres.';
    if (usuario) {
      formularioUsuario.preencher({ id: usuario.id, nome: usuario.nome, login: usuario.login, perfil: usuario.perfil });
    }
    mostrarDescricaoDoPerfil();
    janelaUsuario.showModal();
  }

  function mostrarDescricaoDoPerfil() {
    document.getElementById('dica-perfil').textContent =
      DESCRICAO_PERFIL[document.getElementById('perfil').value] ?? 'O perfil define o que a pessoa pode acessar.';
  }

  function acoesDoUsuario(usuario) {
    if (!podeAlterar(usuario)) {
      return 'Somente Master';
    }
    return criar('span', { class: 'acoes-linha' },
      criar('button', {
        class: 'link-acao', type: 'button', 'aria-label': `Alterar ${usuario.nome}`, aoClick: () => abrirJanela(usuario)
      }, 'Alterar'),
      usuario.id === conectado.id ? null : criar('button', {
        class: 'link-acao link-acao--perigo', type: 'button', 'aria-label': `Excluir ${usuario.nome}`,
        aoClick: () => listaUsuarios.excluir(usuario, {
          titulo: 'Excluir usuário?',
          texto: `${usuario.nome} não poderá mais entrar no sistema. Não é possível desfazer.`,
          mensagem: `Usuário ${usuario.login} excluído.`
        })
      }, 'Excluir'));
  }

  const listaUsuarios = new ListaCadastro({
    servico: Servicos.usuarios,
    textoBusca: u => `${u.nome} ${u.login} ${u.perfil}`,
    colunas: [
      { conteudo: u => (u.id === conectado.id ? `${u.nome} (você)` : u.nome), ordem: u => u.nome, classe: 'coluna-principal' },
      { conteudo: u => u.login, ordem: u => u.login },
      { conteudo: u => u.perfil, ordem: u => u.perfil },
      { conteudo: u => DESCRICAO_PERFIL[u.perfil], ordem: u => u.perfil },
      { conteudo: acoesDoUsuario, classe: 'coluna-acoes' }
    ]
  });

  Interface.preencherOpcoes(document.getElementById('perfil'),
    PERFIS.filter(p => podeAlterar({ perfil: p })).map(p => [p, p]));
  document.getElementById('perfil').addEventListener('change', mostrarDescricaoDoPerfil);
  document.getElementById('novo-usuario').addEventListener('click', () => abrirJanela(null));
  document.getElementById('cancelar-usuario').addEventListener('click', () => janelaUsuario.close());

  listaUsuarios.mostrar();
});

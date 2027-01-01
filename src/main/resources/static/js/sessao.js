'use strict';

/**
 * Login, logout e dados do usuário conectado.
 *
 * Quem bloqueia páginas e dados é o servidor. Aqui o perfil só serve para montar
 * o menu e esconder o que a pessoa não usa.
 */
const Sessao = {

  dados: null,

  async carregar() {
    Sessao.dados = await Api.pedir('GET', 'api/sessao');
  },

  /** Devolve true se usuário e senha conferem. */
  async entrar(login, senha) {
    try {
      await Api.pedir('POST', 'api/login', new URLSearchParams({ login, senha }));
      return true;
    } catch (erro) {
      if (erro.status === 401) {
        return false;
      }
      throw erro;
    }
  },

  async sair() {
    try {
      await Api.pedir('POST', 'api/logout');
    } finally {
      location.replace('index.html');
    }
  },

  /** Usuário conectado { id, nome, perfil, permissoes }, ou null. */
  usuario() {
    return Sessao.dados;
  },

  pode(permissao) {
    return Boolean(Sessao.dados?.permissoes.includes(permissao));
  }
};

// O botão Voltar pode mostrar uma cópia guardada da página: carrega de novo e o servidor confere o acesso.
window.addEventListener('pageshow', evento => {
  if (evento.persisted) {
    location.reload();
  }
});

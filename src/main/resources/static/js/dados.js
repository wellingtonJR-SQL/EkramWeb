'use strict';

/**
 * Comunicação com o servidor (API REST do EKRAM Web).
 *
 * Na Etapa 8 os cadastros ficavam no localStorage; agora ficam no MySQL. O
 * Repositorio guarda em memória a lista recebida do servidor, para a busca, a
 * ordenação e a conferência dos campos responderem na hora.
 */
class ErroApi extends Error {

  /** erros: [{ campo, mensagem }], como o servidor devolve. */
  constructor(status, erros) {
    super(erros.map(e => e.mensagem).join(' '));
    this.status = status;
    this.erros = erros;
  }
}

const Api = {

  async pedir(metodo, endereco, corpo) {
    const opcoes = { method: metodo, headers: { Accept: 'application/json' } };
    if (metodo !== 'GET') {
      // proteção contra CSRF: o servidor manda o código em um cookie e exige que ele volte no cabeçalho
      const codigo = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
      if (codigo) {
        opcoes.headers['X-XSRF-TOKEN'] = decodeURIComponent(codigo[1]);
      }
    }
    if (corpo instanceof URLSearchParams) {
      opcoes.body = corpo;
    } else if (corpo !== undefined) {
      opcoes.headers['Content-Type'] = 'application/json';
      opcoes.body = JSON.stringify(corpo);
    }

    let resposta;
    try {
      resposta = await fetch(endereco, opcoes);
    } catch {
      throw new ErroApi(0, [{ campo: null, mensagem: 'Sem conexão com o servidor.' }]);
    }
    if (resposta.status === 204) {
      return null;
    }
    const dados = await resposta.json().catch(() => null);
    if (resposta.ok) {
      return dados;
    }
    if (resposta.status === 401 && endereco !== 'api/login') {
      location.replace('index.html'); // a sessão acabou
    }
    throw new ErroApi(resposta.status,
      dados?.erros ?? [{ campo: null, mensagem: 'Não foi possível concluir. Tente de novo.' }]);
  }
};

class Repositorio {

  constructor(recurso, campoOrdem) {
    this.endereco = `api/${recurso}`;
    this.campoOrdem = campoOrdem;
    this.itens = [];
  }

  async carregar() {
    this.itens = await Api.pedir('GET', this.endereco);
  }

  /** Todos os registros carregados, em ordem alfabética. */
  listarTodos() {
    return [...this.itens].sort((a, b) =>
      a[this.campoOrdem].localeCompare(b[this.campoOrdem], 'pt-BR', { sensitivity: 'base' }));
  }

  buscarPorId(id) {
    return this.itens.find(item => item.id === Number(id)) ?? null;
  }

  contar() {
    return this.itens.length;
  }

  async salvar(registro) {
    const salvo = registro.id
      ? await Api.pedir('PUT', `${this.endereco}/${registro.id}`, registro)
      : await Api.pedir('POST', this.endereco, { ...registro, id: null });
    this.itens = [...this.itens.filter(item => item.id !== salvo.id), salvo];
    return salvo;
  }

  async excluir(id) {
    await Api.pedir('DELETE', `${this.endereco}/${id}`);
    this.itens = this.itens.filter(item => item.id !== id);
  }
}

const Repositorios = {
  clientes: new Repositorio('clientes', 'nome'),
  fornecedores: new Repositorio('fornecedores', 'razaoSocial'),
  produtos: new Repositorio('produtos', 'nome'),
  usuarios: new Repositorio('usuarios', 'nome')
};

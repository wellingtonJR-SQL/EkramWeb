'use strict';

/**
 * Regras de negócio dos cadastros, como no pacote servico do EKRAM Core.
 *
 * preparar(dados) normaliza o que foi digitado e devolve { registro, erros }.
 * salvar(dados) faz o mesmo e, se não houver erros, grava o registro.
 */
class CadastroServico {

  constructor(repositorio) {
    this.repositorio = repositorio;
  }

  listarTodos() { return this.repositorio.listarTodos(); }
  buscarPorId(id) { return this.repositorio.buscarPorId(id); }
  contar() { return this.repositorio.contar(); }
  carregar() { return this.repositorio.carregar(); }
  excluir(id) { return this.repositorio.excluir(id); }

  /** A conferência daqui é para avisar na hora; o servidor confere tudo de novo. */
  async salvar(dados) {
    const { registro, erros } = this.preparar(dados);
    if (erros.length > 0) {
      return { registro, erros };
    }
    try {
      return { registro: await this.repositorio.salvar(registro), erros };
    } catch (erro) {
      if (!(erro instanceof ErroApi)) {
        throw erro;
      }
      return { registro, erros: erro.erros };
    }
  }

  /** Procura outro registro com o mesmo valor no campo (CPF, CNPJ, login). */
  buscarRepetido(registro, campo) {
    return this.listarTodos().find(r => r[campo] === registro[campo] && r.id !== registro.id) ?? null;
  }

  /** Tira máscaras e espaços dos campos comuns a clientes e fornecedores. */
  normalizarContato(dados) {
    return {
      email: Formatador.limpar(dados.email).toLowerCase(),
      telefone: Formatador.somenteDigitos(dados.telefone),
      cep: Formatador.somenteDigitos(dados.cep),
      logradouro: Formatador.limpar(dados.logradouro),
      bairro: Formatador.limpar(dados.bairro),
      cidade: Formatador.limpar(dados.cidade),
      uf: Formatador.limpar(dados.uf).toUpperCase()
    };
  }
}

class ClienteServico extends CadastroServico {

  preparar(dados) {
    const registro = {
      id: Number(dados.id) || 0,
      nome: Formatador.limpar(dados.nome),
      cpf: Formatador.somenteDigitos(dados.cpf),
      rg: Formatador.limpar(dados.rg),
      ...this.normalizarContato(dados)
    };
    const erros = Validadores.cliente(registro);
    const repetido = this.buscarRepetido(registro, 'cpf');
    if (registro.cpf && repetido) {
      erros.push({ campo: 'cpf', mensagem: `CPF já cadastrado para o cliente ${repetido.nome}.` });
    }
    return { registro, erros };
  }
}

class FornecedorServico extends CadastroServico {

  preparar(dados) {
    const registro = {
      id: Number(dados.id) || 0,
      razaoSocial: Formatador.limpar(dados.razaoSocial),
      nomeFantasia: Formatador.limpar(dados.nomeFantasia),
      cnpj: Formatador.somenteDigitos(dados.cnpj),
      ...this.normalizarContato(dados)
    };
    const erros = Validadores.fornecedor(registro);
    const repetido = this.buscarRepetido(registro, 'cnpj');
    if (registro.cnpj && repetido) {
      erros.push({ campo: 'cnpj', mensagem: `CNPJ já cadastrado para ${repetido.razaoSocial}.` });
    }
    return { registro, erros };
  }
}

class ProdutoServico extends CadastroServico {

  constructor(repositorio, fornecedorRepositorio) {
    super(repositorio);
    this.fornecedorRepositorio = fornecedorRepositorio;
  }

  preparar(dados) {
    const errosDeConversao = [];
    const converter = (campo, conversor) => {
      try {
        return conversor(dados[campo]);
      } catch (erro) {
        errosDeConversao.push({ campo, mensagem: erro.message });
        return 0;
      }
    };

    const registro = {
      id: Number(dados.id) || 0,
      nome: Formatador.limpar(dados.nome),
      fabricante: Formatador.limpar(dados.fabricante),
      descricao: Formatador.limpar(dados.descricao),
      categoria: Formatador.limpar(dados.categoria),
      ncm: Formatador.somenteDigitos(dados.ncm),
      quantidade: converter('quantidade', ConversorNumerico.paraInteiro),
      valor: converter('valor', ConversorNumerico.paraMoeda),
      pesoBruto: converter('pesoBruto', ConversorNumerico.paraDecimal),
      pesoLiquido: converter('pesoLiquido', ConversorNumerico.paraDecimal),
      largura: converter('largura', ConversorNumerico.paraDecimal),
      altura: converter('altura', ConversorNumerico.paraDecimal),
      observacoes: Formatador.limpar(dados.observacoes),
      idFornecedor: Number(dados.idFornecedor) || null
    };

    const erros = errosDeConversao.concat(Validadores.produto(registro));
    if (registro.idFornecedor && !this.fornecedorRepositorio.buscarPorId(registro.idFornecedor)) {
      erros.push({ campo: 'idFornecedor', mensagem: `Fornecedor ${registro.idFornecedor} não existe.` });
    }
    return { registro, erros };
  }

  /** Categorias já usadas, sem repetir, para sugestões e filtros. */
  listarCategorias() {
    const categorias = this.listarTodos().map(p => p.categoria).filter(Boolean);
    return [...new Set(categorias)].sort((a, b) => a.localeCompare(b, 'pt-BR'));
  }
}

class UsuarioServico extends CadastroServico {

  preparar(dados) {
    const atual = this.buscarPorId(dados.id);
    const registro = {
      id: atual ? atual.id : 0,
      nome: Formatador.limpar(dados.nome),
      login: Formatador.limpar(dados.login).toLowerCase(),
      senha: dados.senha || '', // vazia na alteração: o servidor mantém a atual
      perfil: dados.perfil
    };

    const erros = [];
    if (!registro.nome) {
      erros.push({ campo: 'nome', mensagem: 'Nome é obrigatório.' });
    }
    if (!/^[a-z0-9._-]{3,}$/.test(registro.login)) {
      erros.push({ campo: 'login', mensagem: 'Use pelo menos 3 letras ou números, sem espaços nem acentos.' });
    } else if (this.buscarRepetido(registro, 'login')) {
      erros.push({ campo: 'login', mensagem: 'Este usuário já existe. Escolha outro.' });
    }
    if (!PERFIS.includes(registro.perfil)) {
      erros.push({ campo: 'perfil', mensagem: 'Escolha um perfil.' });
    } else if (atual && registro.perfil !== 'Master' && this.ehUnicoMaster(atual)) {
      erros.push({ campo: 'perfil', mensagem: 'O sistema precisa de pelo menos um usuário Master.' });
    }
    if (dados.senha || !atual) {
      if (registro.senha.length < 8) {
        erros.push({ campo: 'senha', mensagem: 'A senha deve ter pelo menos 8 caracteres.' });
      }
      if (dados.confirmacao !== dados.senha) {
        erros.push({ campo: 'confirmacao', mensagem: 'As senhas não são iguais.' });
      }
    }
    return { registro, erros };
  }

  ehUnicoMaster(usuario) {
    return usuario.perfil === 'Master'
      && this.listarTodos().filter(u => u.perfil === 'Master').length === 1;
  }
}

const PERFIS = ['Master', 'Gerente', 'Atendente', 'Financeiro'];

/** Cálculos usados enquanto o usuário digita; as listas e os totais vêm prontos do servidor. */
const CalculadoraEstoque = {

  ESTOQUE_MINIMO_PADRAO: 10,

  /** Quantidade x valor unitário. A conta é feita em centavos para não perder precisão. */
  valorEmEstoque(produto) {
    return Math.round(produto.valor * 100) * produto.quantidade / 100;
  },

  precisaReposicao(quantidade, estoqueMinimo) {
    return quantidade <= estoqueMinimo;
  }
};

const Servicos = {
  clientes: new ClienteServico(Repositorios.clientes),
  fornecedores: new FornecedorServico(Repositorios.fornecedores),
  produtos: new ProdutoServico(Repositorios.produtos, Repositorios.fornecedores),
  usuarios: new UsuarioServico(Repositorios.usuarios)
};

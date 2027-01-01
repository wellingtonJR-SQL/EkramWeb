'use strict';

/**
 * Validação de documentos brasileiros (módulo 11), e-mail e UF.
 * Mesmas regras da classe validacao.Documentos do EKRAM Core.
 */
const Documentos = {

  UFS: ['AC', 'AL', 'AP', 'AM', 'BA', 'CE', 'DF', 'ES', 'GO', 'MA', 'MT', 'MS', 'MG', 'PA',
    'PB', 'PR', 'PE', 'PI', 'RJ', 'RN', 'RS', 'RO', 'RR', 'SC', 'SP', 'SE', 'TO'],

  cpfValido(cpf) {
    const d = Formatador.somenteDigitos(cpf);
    if (d.length !== 11 || Documentos.todosIguais(d)) {
      return false;
    }
    return d.slice(9) === Documentos.digitosVerificadoresCpf(d.slice(0, 9));
  },

  cnpjValido(cnpj) {
    const d = Formatador.somenteDigitos(cnpj);
    if (d.length !== 14 || Documentos.todosIguais(d)) {
      return false;
    }
    return d.slice(12) === Documentos.digitosVerificadoresCnpj(d.slice(0, 12));
  },

  /** Ex.: "529982247" devolve "25". */
  digitosVerificadoresCpf(base) {
    const calcular = (numeros, pesoInicial) => {
      const soma = [...numeros].reduce((total, n, i) => total + Number(n) * (pesoInicial - i), 0);
      const resto = (soma * 10) % 11;
      return resto === 10 ? 0 : resto;
    };
    const dv1 = calcular(base, 10);
    const dv2 = calcular(base + dv1, 11);
    return `${dv1}${dv2}`;
  },

  /** Ex.: "112223330001" devolve "81". */
  digitosVerificadoresCnpj(base) {
    const pesos = [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];
    const calcular = (numeros, pesosUsados) => {
      const soma = [...numeros].reduce((total, n, i) => total + Number(n) * pesosUsados[i], 0);
      const resto = soma % 11;
      return resto < 2 ? 0 : 11 - resto;
    };
    const dv1 = calcular(base, pesos.slice(1));
    const dv2 = calcular(base + dv1, pesos);
    return `${dv1}${dv2}`;
  },

  emailValido(email) {
    return /^[\w.+-]+@[\w-]+(\.[\w-]+)+$/.test(email);
  },

  ufValida(uf) {
    return Documentos.UFS.includes(uf);
  },

  todosIguais(digitos) {
    return /^(\d)\1*$/.test(digitos);
  },

  /**
   * Descobre a UF pela faixa do CEP definida pelos Correios. Devolve '' se não reconhecer.
   * Cada item da tabela é [três primeiros dígitos do último CEP da faixa, UF].
   */
  ufDoCep(cep) {
    const d = Formatador.somenteDigitos(cep);
    if (d.length !== 8 || Number(d.slice(0, 3)) < 10) {
      return '';
    }
    const faixas = [
      [199, 'SP'], [289, 'RJ'], [299, 'ES'], [399, 'MG'], [489, 'BA'], [499, 'SE'], [569, 'PE'],
      [579, 'AL'], [589, 'PB'], [599, 'RN'], [639, 'CE'], [649, 'PI'], [659, 'MA'], [688, 'PA'],
      [689, 'AP'], [692, 'AM'], [693, 'RR'], [698, 'AM'], [699, 'AC'], [727, 'DF'], [729, 'GO'],
      [736, 'DF'], [767, 'GO'], [769, 'RO'], [779, 'TO'], [788, 'MT'], [789, ''], [799, 'MS'],
      [879, 'PR'], [899, 'SC'], [999, 'RS']
    ];
    const prefixo = Number(d.slice(0, 3));
    return faixas.find(([fim]) => prefixo <= fim)[1];
  }
};

/**
 * Validadores de cada cadastro. Recebem os dados já normalizados e devolvem a
 * lista de erros: [{ campo, mensagem }]. Lista vazia significa dados válidos.
 */
const Validadores = {

  /** Regras iguais para clientes e fornecedores (ValidadorEndereco no Core). */
  contatoEEndereco(c) {
    const erros = [];
    if (c.email && !Documentos.emailValido(c.email)) {
      erros.push({ campo: 'email', mensagem: 'E-mail inválido.' });
    }
    if (c.telefone && c.telefone.length < 10) {
      erros.push({ campo: 'telefone', mensagem: 'Telefone deve ter DDD + número.' });
    }
    if (c.cep && c.cep.length !== 8) {
      erros.push({ campo: 'cep', mensagem: 'CEP deve ter 8 dígitos.' });
    }
    if (c.uf && !Documentos.ufValida(c.uf)) {
      erros.push({ campo: 'uf', mensagem: `UF inválida: ${c.uf}` });
    }
    return erros;
  },

  cliente(c) {
    const erros = [];
    if (!c.nome) {
      erros.push({ campo: 'nome', mensagem: 'Nome é obrigatório.' });
    }
    if (!Documentos.cpfValido(c.cpf)) {
      erros.push({ campo: 'cpf', mensagem: 'CPF inválido.' });
    }
    return erros.concat(Validadores.contatoEEndereco(c));
  },

  fornecedor(f) {
    const erros = [];
    if (!f.razaoSocial) {
      erros.push({ campo: 'razaoSocial', mensagem: 'Razão social é obrigatória.' });
    }
    if (!Documentos.cnpjValido(f.cnpj)) {
      erros.push({ campo: 'cnpj', mensagem: 'CNPJ inválido.' });
    }
    return erros.concat(Validadores.contatoEEndereco(f));
  },

  produto(p) {
    const erros = [];
    if (!p.nome) {
      erros.push({ campo: 'nome', mensagem: 'Nome do produto é obrigatório.' });
    }
    if (p.quantidade < 0) {
      erros.push({ campo: 'quantidade', mensagem: 'Quantidade não pode ser negativa.' });
    }
    if (p.valor < 0) {
      erros.push({ campo: 'valor', mensagem: 'Valor não pode ser negativo.' });
    }
    if (p.valor > 999999999.99) {
      erros.push({ campo: 'valor', mensagem: 'O valor máximo é R$ 999.999.999,99.' });
    }
    for (const campo of ['pesoBruto', 'pesoLiquido', 'largura', 'altura']) {
      if (p[campo] < 0) {
        erros.push({ campo, mensagem: 'Pesos e dimensões não podem ser negativos.' });
      } else if (p[campo] > 999999.999) {
        erros.push({ campo, mensagem: 'Pesos e dimensões vão até 999.999,999.' });
      }
    }
    if (p.pesoLiquido > p.pesoBruto && p.pesoBruto > 0) {
      erros.push({ campo: 'pesoLiquido', mensagem: 'Peso líquido não pode ser maior que o peso bruto.' });
    }
    if (p.ncm && p.ncm.length !== 8) {
      erros.push({ campo: 'ncm', mensagem: 'NCM deve ter 8 dígitos.' });
    }
    return erros;
  }
};

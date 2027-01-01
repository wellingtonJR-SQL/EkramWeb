'use strict';

/**
 * Formatação e conversão dos dados digitados.
 * Mesmas regras das classes util.Formatador e util.ConversorNumerico do EKRAM Core.
 */
const Formatador = {

  /** Remove tudo que não for dígito. Nulo vira texto vazio. */
  somenteDigitos(texto) {
    return String(texto ?? '').replace(/\D/g, '');
  },

  /** Remove espaços das pontas. Nulo vira texto vazio. */
  limpar(texto) {
    return String(texto ?? '').trim();
  },

  cpf(valor) { return Mascara.completa(valor, 11, 'cpf'); },
  cnpj(valor) { return Mascara.completa(valor, 14, 'cnpj'); },
  cep(valor) { return Mascara.completa(valor, 8, 'cep'); },
  ncm(valor) { return Mascara.completa(valor, 8, 'ncm'); },

  telefone(valor) {
    const digitos = Formatador.somenteDigitos(valor);
    return digitos.length === 10 || digitos.length === 11 ? Mascara.aplicar('telefone', digitos) : digitos;
  },

  moeda(valor) {
    return Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  },

  /** Valor em reais sem o símbolo, para preencher campos: 1234.5 vira "1.234,50". */
  valor(numero) {
    return Number(numero || 0).toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  },

  /** Peso ou medida: 1.5 vira "1,5". Sem separador de milhar, para não confundir com decimal. */
  medida(numero) {
    return Number(numero || 0).toLocaleString('pt-BR', { maximumFractionDigits: 3, useGrouping: false });
  },

  inteiro(numero) {
    return Number(numero || 0).toLocaleString('pt-BR');
  },

  /** "1 produto", "2 produtos". */
  contagem(quantidade, singular, plural) {
    return `${Formatador.inteiro(quantidade)} ${quantidade === 1 ? singular : plural}`;
  }
};

/** Máscaras aplicadas enquanto o usuário digita. Cada # recebe um dígito. */
const Mascara = {

  MODELOS: {
    cpf: '###.###.###-##',
    cnpj: '##.###.###/####-##',
    cep: '#####-###',
    ncm: '####.##.##'
  },

  aplicar(tipo, texto) {
    const digitos = Formatador.somenteDigitos(texto);
    const modelo = tipo === 'telefone'
      ? (digitos.length > 10 ? '(##) #####-####' : '(##) ####-####')
      : Mascara.MODELOS[tipo];

    let resultado = '';
    let posicao = 0;
    for (const caractere of modelo) {
      if (posicao >= digitos.length) {
        break;
      }
      resultado += caractere === '#' ? digitos[posicao++] : caractere;
    }
    return resultado;
  },

  /** Só aplica a máscara quando o número está completo (igual ao Formatador do Core). */
  completa(valor, tamanho, tipo) {
    const digitos = Formatador.somenteDigitos(valor);
    return digitos.length === tamanho ? Mascara.aplicar(tipo, digitos) : digitos;
  }
};

const ConversorNumerico = {

  /** Aceita "1.234,56" e "1234.56". Texto vazio vira zero. */
  paraDecimal(texto) {
    let t = Formatador.limpar(texto);
    if (t === '') {
      return 0;
    }
    if (t.includes(',')) {
      t = t.replace(/\./g, '').replace(',', '.');
    }
    if (!/^[+-]?(\d+(\.\d*)?|\.\d+)$/.test(t)) {
      throw new Error(`Valor numérico inválido: "${texto}"`);
    }
    return Number(t);
  },

  /**
   * Dinheiro tem duas casas decimais. Por isso "1.234" (três dígitos depois do
   * ponto) é lido como mil duzentos e trinta e quatro reais.
   */
  paraMoeda(texto) {
    const t = Formatador.limpar(texto);
    const numero = /^[+-]?\d{1,3}(\.\d{3})+$/.test(t)
      ? Number(t.replace(/\./g, ''))
      : ConversorNumerico.paraDecimal(t);
    return Math.round(numero * 100) / 100;
  },

  paraInteiro(texto) {
    const t = Formatador.limpar(texto);
    if (t === '') {
      return 0;
    }
    if (!/^[+-]?\d+$/.test(t)) {
      throw new Error('Digite um número inteiro, sem ponto nem vírgula.');
    }
    return Number(t);
  }
};

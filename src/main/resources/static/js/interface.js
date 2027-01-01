'use strict';

/** Cria um elemento HTML. Textos entram como texto puro, nunca como HTML. */
function criar(tag, atributos = {}, ...filhos) {
  const elemento = document.createElement(tag);
  for (const [nome, valor] of Object.entries(atributos)) {
    if (nome.startsWith('ao')) {
      elemento.addEventListener(nome.slice(2).toLowerCase(), valor);
    } else if (valor !== null && valor !== false) {
      elemento.setAttribute(nome, valor === true ? '' : valor);
    }
  }
  elemento.append(...filhos.filter(f => f !== null));
  return elemento;
}

/** Partes comuns a todas as páginas: menu, avisos, confirmação e formulários. */
const Interface = {

  async iniciar() {
    Interface.iniciarMenu();
    Interface.mostrarAvisoPendente();
    await Sessao.carregar();
    Interface.aplicarPermissoes();
    document.documentElement.classList.add('pronto');
  },

  /** Falha de comunicação ou erro do servidor fora de um formulário. */
  falha(erro) {
    console.error(erro);
    Interface.avisar(erro.message, 'erro');
  },

  /** Remove da página o que o perfil do usuário não pode acessar. */
  aplicarPermissoes() {
    const usuario = Sessao.usuario();
    if (!usuario) {
      return;
    }
    for (const elemento of document.querySelectorAll('[data-permissao]')) {
      if (!Sessao.pode(elemento.dataset.permissao)) {
        elemento.remove();
      }
    }
    for (const elemento of document.querySelectorAll('[data-usuario]')) {
      elemento.textContent = usuario[elemento.dataset.usuario];
    }
  },

  iniciarMenu() {
    const botaoMenu = document.getElementById('botao-menu');
    const menu = document.getElementById('menu');
    botaoMenu?.addEventListener('click', () => {
      const aberto = menu.classList.toggle('menu--aberto');
      botaoMenu.setAttribute('aria-expanded', String(aberto));
    });
    document.getElementById('botao-sair')?.addEventListener('click', Sessao.sair);
  },

  /** Mostra uma mensagem curta no canto da tela. */
  avisar(mensagem, tipo = 'sucesso') {
    const aviso = criar('p', { class: `aviso aviso--${tipo}` }, mensagem);
    document.getElementById('avisos').append(aviso);
    setTimeout(() => aviso.remove(), 5000);
  },

  /** Guarda a mensagem para aparecer na próxima página aberta. */
  avisarNaProximaPagina(mensagem, tipo = 'sucesso') {
    sessionStorage.setItem('ekram.aviso', JSON.stringify({ mensagem, tipo }));
  },

  mostrarAvisoPendente() {
    const texto = sessionStorage.getItem('ekram.aviso');
    if (texto && document.getElementById('avisos')) {
      sessionStorage.removeItem('ekram.aviso');
      const { mensagem, tipo } = JSON.parse(texto);
      Interface.avisar(mensagem, tipo);
    }
  },

  /** Abre uma janela de confirmação e devolve uma Promise com true ou false. */
  confirmar({ titulo, texto, acao }) {
    return new Promise(resolver => {
      const janela = criar('dialog', { class: 'janela', 'aria-labelledby': 'confirmacao-titulo' },
        criar('form', { method: 'dialog' },
          criar('h2', { id: 'confirmacao-titulo' }, titulo),
          criar('p', {}, texto),
          criar('div', { class: 'acoes' },
            criar('button', { class: 'botao botao--perigo', value: 'sim' }, acao),
            criar('button', { class: 'botao botao--secundario', value: 'nao', autofocus: true }, 'Cancelar'))));
      janela.addEventListener('close', () => {
        janela.remove();
        resolver(janela.returnValue === 'sim');
      });
      document.body.append(janela);
      janela.showModal();
    });
  },

  /** Régua de estoque: a faixa amarela vai de zero até o estoque mínimo. */
  reguaDeEstoque(quantidade, minimo = CalculadoraEstoque.ESTOQUE_MINIMO_PADRAO) {
    const baixo = CalculadoraEstoque.precisaReposicao(quantidade, minimo);
    // O estoque mínimo fica sempre em 25% da régua; a régua cheia vale 4 vezes o mínimo.
    const percentual = Math.min(100, quantidade / Math.max(1, minimo) * 25);
    const nivel = criar('span', { class: 'regua-nivel' });
    nivel.style.width = `${percentual}%`;
    return criar('span', { class: `estoque${baixo ? ' estoque--baixo' : ''}` },
      criar('span', { class: 'estoque-numero' }, Formatador.inteiro(quantidade)),
      criar('span', { class: 'regua', 'aria-hidden': 'true' }, nivel),
      baixo ? criar('span', { class: 'estoque-texto' }, quantidade === 0 ? 'Sem estoque' : 'Repor') : null);
  },

  /** Preenche um <select> com [valor, texto], mantendo as opções que já existem. */
  preencherOpcoes(select, opcoes) {
    select.append(...opcoes.map(([valor, texto]) => criar('option', { value: valor }, texto)));
  },

  /** Gera um arquivo CSV que o Excel abre direto em português (separado por ";"). */
  baixarCsv(nomeArquivo, linhas) {
    const celula = valor => {
      let texto = String(valor ?? '');
      if (/^[=+\-@]/.test(texto)) {
        texto = `'${texto}`; // impede que o Excel execute o texto como fórmula
      }
      return `"${texto.replace(/"/g, '""')}"`;
    };
    const conteudo = '\uFEFF' + linhas.map(linha => linha.map(celula).join(';')).join('\r\n');
    const endereco = URL.createObjectURL(new Blob([conteudo], { type: 'text/csv;charset=utf-8' }));
    criar('a', { href: endereco, download: nomeArquivo }).click();
    setTimeout(() => URL.revokeObjectURL(endereco), 1000);
  },

  /** Abre a impressão com a data e o nome de quem emitiu. */
  imprimir() {
    const emissao = document.getElementById('emissao');
    emissao.textContent = `Emitido em ${new Date().toLocaleString('pt-BR')} por ${Sessao.usuario().nome}`;
    window.print();
  }
};

/**
 * Formulário com máscaras e validação campo a campo.
 *
 * - ao sair de um campo alterado, mostra o erro daquele campo;
 * - ao salvar, mostra todos os erros e leva o foco ao primeiro;
 * - sem erros, chama aoSalvar(registro).
 */
class Formulario {

  constructor(form, { servico, aoSalvar }) {
    this.form = form;
    this.servico = servico;
    this.aoSalvar = aoSalvar;
    this.visitados = new Set();
    this.resumo = form.querySelector('.resumo-erros');

    for (const campo of this.campos()) {
      const erro = criar('p', { class: 'erro', id: `erro-${campo.id}`, hidden: true });
      campo.closest('.campo').append(erro);
      const descricao = campo.getAttribute('aria-describedby');
      campo.setAttribute('aria-describedby', [descricao, erro.id].filter(Boolean).join(' '));
      if (campo.dataset.mascara) {
        campo.addEventListener('input', () => Formulario.mascarar(campo));
      }
    }

    form.addEventListener('change', evento => this.conferirCampo(evento.target));
    form.addEventListener('submit', evento => {
      evento.preventDefault();
      this.salvar().catch(Interface.falha);
    });
  }

  campos() {
    return [...this.form.elements].filter(c => c.name && c.type !== 'hidden');
  }

  dados() {
    return Object.fromEntries(new FormData(this.form));
  }

  /** Coloca os valores nos campos, já com máscara. */
  preencher(valores) {
    for (const [nome, valor] of Object.entries(valores)) {
      const campo = this.form.elements[nome];
      if (campo) {
        campo.value = campo.dataset.mascara ? Mascara.aplicar(campo.dataset.mascara, valor) : valor ?? '';
      }
    }
  }

  /** Volta ao estado inicial, sem valores nem mensagens. */
  limpar() {
    this.form.reset();
    this.form.elements.id.value = '';
    this.visitados.clear();
    this.mostrarErros([]);
  }

  conferirCampo(campo) {
    if (!campo.name) {
      return;
    }
    this.visitados.add(campo.name);
    const { registro, erros } = this.servico.preparar(this.dados());
    const comErro = erros.some(e => e.campo === campo.name);
    if (campo.dataset.numero && campo.value.trim() && !comErro) {
      // mostra como o número digitado foi entendido: "2.5" vira "2,50"
      campo.value = Formatador[campo.dataset.numero](registro[campo.name]);
    }
    this.mostrarErros(erros.filter(e => this.visitados.has(e.campo)));
  }

  mostrarErros(erros) {
    for (const campo of this.campos()) {
      const erro = erros.find(e => e.campo === campo.name);
      const texto = document.getElementById(`erro-${campo.id}`);
      texto.textContent = erro ? erro.mensagem : '';
      texto.hidden = !erro;
      campo.setAttribute('aria-invalid', String(Boolean(erro)));
    }
    this.resumo.hidden = true;
  }

  async salvar() {
    const botao = this.form.querySelector('[type=submit]');
    botao.disabled = true; // evita gravar duas vezes com um clique duplo
    const { registro, erros } = await this.servico.salvar(this.dados()).finally(() => {
      botao.disabled = false;
    });
    if (erros.length === 0) {
      this.aoSalvar(registro);
      return;
    }
    this.campos().forEach(c => this.visitados.add(c.name));
    this.mostrarErros(erros);
    const semCampo = erros.filter(e => !this.form.elements[e.campo]).map(e => e.mensagem);
    const quantidade = new Set(erros.map(e => e.campo)).size;
    if (semCampo.length > 0) {
      this.resumo.textContent = `Nada foi gravado. ${semCampo.join(' ')}`;
    } else {
      this.resumo.textContent = quantidade === 1
        ? 'Nada foi gravado. Corrija o campo destacado.'
        : `Nada foi gravado. Corrija os ${quantidade} campos destacados.`;
    }
    this.resumo.hidden = false;
    this.campos().find(c => c.getAttribute('aria-invalid') === 'true')?.focus();
  }

  /** Aplica a máscara sem tirar o cursor do lugar. */
  static mascarar(campo) {
    const digitosAntes = Formatador.somenteDigitos(campo.value.slice(0, campo.selectionStart)).length;
    campo.value = Mascara.aplicar(campo.dataset.mascara, campo.value);
    let posicao = 0;
    for (let digitos = 0; posicao < campo.value.length && digitos < digitosAntes; posicao++) {
      if (/\d/.test(campo.value[posicao])) {
        digitos++;
      }
    }
    campo.setSelectionRange(posicao, posicao);
  }
}

/**
 * Tabela de cadastro com busca, ordenação pelo cabeçalho e exclusão.
 *
 * colunas: lista de { conteudo(registro), ordem(registro), classe } na ordem do HTML.
 */
class ListaCadastro {

  constructor({ servico, colunas, textoBusca, filtro, aoMudar }) {
    this.servico = servico;
    this.colunas = colunas;
    this.textoBusca = textoBusca;
    this.filtro = filtro ?? (() => true);
    this.aoMudar = aoMudar ?? (() => {});
    this.tabela = document.querySelector('.tabela');
    this.busca = document.getElementById('busca');
    this.contador = document.getElementById('contador');
    this.vazio = document.getElementById('lista-vazia');
    this.semResultado = document.getElementById('sem-resultado');
    this.titulos = [...this.tabela.querySelectorAll('thead th')];
    this.ordem = { coluna: 0, sentido: 1 };

    this.busca.addEventListener('input', () => this.mostrar());
    this.titulos.forEach((titulo, i) => {
      titulo.querySelector('button')?.addEventListener('click', () => this.ordenarPor(i));
    });
  }

  ordenarPor(coluna) {
    const mesma = this.ordem.coluna === coluna;
    this.ordem = { coluna, sentido: mesma ? -this.ordem.sentido : 1 };
    this.mostrar();
  }

  /** Busca sem diferenciar maiúsculas e acentos; números funcionam com ou sem máscara. */
  encontra(registro) {
    const simplificar = t => t.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
    const procurado = simplificar(this.busca.value.trim());
    const texto = simplificar(this.textoBusca(registro));
    const digitos = /^[\d.\-/()\s]+$/.test(procurado) ? Formatador.somenteDigitos(procurado) : '';
    return texto.includes(procurado)
      || (digitos.length >= 3 && texto.split(' ').some(parte => parte.includes(digitos)));
  }

  mostrar() {
    const todos = this.servico.listarTodos();
    const visiveis = todos.filter(r => this.encontra(r) && this.filtro(r));
    const { ordem } = this.colunas[this.ordem.coluna];
    visiveis.sort((a, b) => {
      const x = ordem(a);
      const y = ordem(b);
      const resultado = typeof x === 'number' ? x - y : x.localeCompare(y, 'pt-BR', { sensitivity: 'base' });
      return resultado * this.ordem.sentido;
    });

    this.titulos.forEach((titulo, i) => {
      titulo.removeAttribute('aria-sort');
      if (i === this.ordem.coluna) {
        titulo.setAttribute('aria-sort', this.ordem.sentido === 1 ? 'ascending' : 'descending');
      }
    });
    this.tabela.tBodies[0].replaceChildren(...visiveis.map(r => this.linha(r)));
    this.tabela.hidden = visiveis.length === 0;
    this.vazio.hidden = todos.length > 0;
    this.semResultado.hidden = todos.length === 0 || visiveis.length > 0;
    this.contador.textContent = visiveis.length === todos.length
      ? `${todos.length} no total`
      : `${visiveis.length} de ${todos.length}`;
    this.aoMudar(visiveis);
  }

  linha(registro) {
    return criar('tr', {}, ...this.colunas.map((coluna, i) =>
      criar('td', { class: coluna.classe ?? null, 'data-rotulo': this.titulos[i].textContent.trim() },
        coluna.conteudo(registro))));
  }

  /** Links de alterar e excluir da última coluna. */
  static acoes(nome, { endereco, aoExcluir }) {
    return criar('span', { class: 'acoes-linha' },
      criar('a', { class: 'link-acao', href: endereco, 'aria-label': `Alterar ${nome}` }, 'Alterar'),
      criar('button', {
        class: 'link-acao link-acao--perigo', type: 'button', 'aria-label': `Excluir ${nome}`, aoClick: aoExcluir
      }, 'Excluir'));
  }

  /** Pede confirmação, exclui e atualiza a tabela. */
  async excluir(registro, { titulo, texto, mensagem }) {
    if (await Interface.confirmar({ titulo, texto, acao: 'Excluir' })) {
      try {
        await this.servico.excluir(registro.id);
        Interface.avisar(mensagem);
      } catch (erro) {
        Interface.falha(erro);
        await this.servico.carregar();
      }
      this.mostrar();
    }
  }
}

/** Páginas de cadastro: abre vazio para incluir ou preenchido (?id=) para alterar. */
function iniciarPaginaDeCadastro({ servico, lista, nomeTipo, tituloAlterar, mensagem, paraCampos }) {
  const form = document.querySelector('form.cadastro');
  const id = new URLSearchParams(location.search).get('id');

  const formulario = new Formulario(form, {
    servico,
    aoSalvar(registro) {
      Interface.avisarNaProximaPagina(mensagem(registro, Boolean(id)));
      location.href = lista;
    }
  });

  if (id) {
    const registro = servico.buscarPorId(id);
    if (!registro) {
      Interface.avisarNaProximaPagina(`${nomeTipo} não encontrado. Ele pode ter sido excluído.`, 'erro');
      location.replace(lista);
      return formulario;
    }
    formulario.preencher(paraCampos ? paraCampos(registro) : registro);
    document.querySelector('h1').textContent = tituloAlterar;
    document.title = `${tituloAlterar} | EKRAM Web`;
    form.querySelector('[type=submit]').textContent = 'Salvar alterações';
  }
  return formulario;
}

/** Sugere a UF a partir do CEP, se o usuário ainda não escolheu uma. */
function sugerirUfPeloCep(form) {
  const { cep, uf } = form.elements;
  cep.addEventListener('change', () => {
    const sugestao = Documentos.ufDoCep(cep.value);
    if (sugestao && !uf.value) {
      uf.value = sugestao;
    }
  });
}

// Impede que um formulário seja enviado pelo navegador antes de a página terminar de carregar.
document.addEventListener('submit', evento => {
  if (evento.target.method !== 'dialog') {
    evento.preventDefault();
  }
}, true);

const interfacePronta = Interface.iniciar();

/** Cada página monta o seu conteúdo depois que o usuário conectado foi carregado. */
function aoIniciar(montar) {
  interfacePronta.then(montar).catch(Interface.falha);
}

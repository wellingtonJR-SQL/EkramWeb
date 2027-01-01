'use strict';

const formLogin = document.getElementById('form-login');
const erroLogin = document.getElementById('erro-login');

function mostrarErroLogin(mensagem, campo) {
  erroLogin.textContent = mensagem;
  erroLogin.hidden = false;
  campo.focus();
}

formLogin.addEventListener('submit', async evento => {
  evento.preventDefault();
  const { login, senha } = formLogin.elements;
  erroLogin.hidden = true;

  if (!login.value.trim()) {
    mostrarErroLogin('Digite o usuário.', login);
  } else if (!senha.value) {
    mostrarErroLogin('Digite a senha.', senha);
  } else {
    try {
      if (await Sessao.entrar(login.value, senha.value)) {
        location.replace('painel.html');
      } else {
        // mesma mensagem nos dois casos, para não revelar quais usuários existem
        senha.value = '';
        mostrarErroLogin('Usuário ou senha inválidos.', senha);
      }
    } catch (erro) {
      mostrarErroLogin(erro.message, senha);
    }
  }
});

document.getElementById('mostrar-senha').addEventListener('change', evento => {
  formLogin.elements.senha.type = evento.target.checked ? 'text' : 'password';
});

async function prepararEntrada() {
  await Sessao.carregar();
  if (Sessao.usuario()) {
    location.replace('painel.html');
    return;
  }
  // Contas de demonstração: um clique preenche o formulário.
  const contas = await Api.pedir('GET', 'api/demonstracao');
  if (contas.length === 0) {
    document.querySelector('.contas').remove();
    return;
  }
  for (const botao of document.querySelectorAll('[data-conta]')) {
    const conta = contas.find(c => c.login === botao.dataset.conta);
    botao.addEventListener('click', () => {
      formLogin.elements.login.value = conta.login;
      formLogin.elements.senha.value = conta.senha;
      formLogin.querySelector('[type=submit]').focus();
    });
  }
}

const notaEntrada = sessionStorage.getItem('ekram.entrada');
if (notaEntrada) {
  sessionStorage.removeItem('ekram.entrada');
  const nota = document.getElementById('nota-entrada');
  nota.textContent = notaEntrada;
  nota.hidden = false;
}

prepararEntrada().catch(erro => mostrarErroLogin(erro.message, formLogin.elements.login));

package br.com.ekram.servico;

import br.com.ekram.model.Endereco;
import br.com.ekram.util.Formatador;

/**
 * Padroniza dados digitados antes de validar e gravar: remove máscaras,
 * espaços extras e coloca a UF em maiúsculas.
 *
 * No desktop isso era feito dentro dos listeners dos botões (TelaClientes.alterar,
 * Principal.abrirCadastroCliente...), misturando interface com regra de negócio.
 */
final class NormalizadorCadastro {

    private NormalizadorCadastro() {
    }

    static String texto(String s) {
        return Formatador.limpar(s);
    }

    static String digitos(String s) {
        return Formatador.somenteDigitos(s);
    }

    static Endereco endereco(Endereco e) {
        if (e == null) {
            return new Endereco();
        }
        return new Endereco(digitos(e.getCep()), texto(e.getLogradouro()), texto(e.getBairro()),
                texto(e.getCidade()), texto(e.getUf()).toUpperCase());
    }
}

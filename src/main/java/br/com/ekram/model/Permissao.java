package br.com.ekram.model;

import java.util.Locale;

/** Áreas do sistema e os endereços (páginas e API) que cada uma libera. */
public enum Permissao {

    CLIENTES("/clientes.html", "/cliente-form.html", "/api/clientes/**"),
    FORNECEDORES("/fornecedores.html", "/fornecedor-form.html", "/api/fornecedores/**"),
    PRODUTOS("/produtos.html", "/produto-form.html", "/api/produtos/**"),
    REPOSICAO("/reposicao.html", "/api/reposicao/**"),
    RELATORIO("/relatorio.html", "/api/relatorio/**"),
    USUARIOS("/usuarios.html", "/api/usuarios/**");

    private final String[] enderecos;

    Permissao(String... enderecos) {
        this.enderecos = enderecos;
    }

    public String[] getEnderecos() {
        return enderecos.clone();
    }

    /** Nome usado nas páginas, no atributo data-permissao. */
    public String getNome() {
        return name().toLowerCase(Locale.ROOT);
    }
}

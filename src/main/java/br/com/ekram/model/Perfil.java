package br.com.ekram.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/** Perfis de usuário do documento de projeto e o que cada um acessa (RF11). */
public enum Perfil {

    MASTER("Master", EnumSet.allOf(Permissao.class)),
    GERENTE("Gerente", EnumSet.of(Permissao.CLIENTES, Permissao.FORNECEDORES, Permissao.RELATORIO,
            Permissao.USUARIOS)),
    ATENDENTE("Atendente", EnumSet.of(Permissao.CLIENTES, Permissao.FORNECEDORES, Permissao.PRODUTOS,
            Permissao.REPOSICAO)),
    FINANCEIRO("Financeiro", EnumSet.of(Permissao.CLIENTES, Permissao.FORNECEDORES, Permissao.PRODUTOS,
            Permissao.REPOSICAO, Permissao.RELATORIO));

    private final String nome;
    private final Set<Permissao> permissoes;

    Perfil(String nome, Set<Permissao> permissoes) {
        this.nome = nome;
        this.permissoes = Collections.unmodifiableSet(permissoes);
    }

    public String getNome() { return nome; }
    public Set<Permissao> getPermissoes() { return permissoes; }

    public boolean pode(Permissao permissao) {
        return permissoes.contains(permissao);
    }

    /** Procura pelo nome mostrado na tela ("Master", "Gerente"...). */
    public static Optional<Perfil> porNome(String nome) {
        return Arrays.stream(values()).filter(p -> p.nome.equals(nome)).findFirst();
    }
}

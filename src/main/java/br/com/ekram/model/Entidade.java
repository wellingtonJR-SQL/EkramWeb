package br.com.ekram.model;

/**
 * Contrato comum das entidades persistidas: todas possuem um identificador.
 * Permite que repositórios genéricos (ex.: em memória) trabalhem com qualquer entidade.
 */
public interface Entidade {

    int getId();

    void setId(int id);

    /** Entidade ainda não persistida (id 0). */
    default boolean isNova() {
        return getId() <= 0;
    }
}

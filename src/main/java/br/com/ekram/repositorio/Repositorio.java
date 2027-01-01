package br.com.ekram.repositorio;

import java.util.List;
import java.util.Optional;

/**
 * Operações básicas de persistência (padrão Repository).
 *
 * Os serviços conhecem apenas esta abstração. Qualquer implementação
 * (MySQL/JDBC, memória, futuramente JPA na versão web) pode ser trocada
 * sem alterar as regras de negócio (Inversão de Dependência e Substituição de Liskov).
 */
public interface Repositorio<T> {

    /** Persiste e devolve a entidade já com o id gerado. */
    T inserir(T entidade);

    void atualizar(T entidade);

    void excluir(int id);

    Optional<T> buscarPorId(int id);

    List<T> listarTodos();

    default int contar() {
        return listarTodos().size();
    }
}

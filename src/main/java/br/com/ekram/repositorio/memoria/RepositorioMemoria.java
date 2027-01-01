package br.com.ekram.repositorio.memoria;

import br.com.ekram.excecao.PersistenciaException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import br.com.ekram.model.Entidade;
import br.com.ekram.repositorio.Repositorio;

/**
 * Implementação genérica em memória. Usada nos testes do main() e útil para
 * protótipos da versão web sem banco de dados.
 *
 * Substitui as listas estáticas e globais (Principal.clientes, fornecedores,
 * produtos) que o desktop mantinha sincronizadas "na mão" com o banco.
 */
public abstract class RepositorioMemoria<T extends Entidade> implements Repositorio<T> {

    private final Map<Integer, T> dados = new LinkedHashMap<>();
    private int sequencia = 0;

    /** Ordem de listagem (equivale ao ORDER BY das consultas SQL). */
    protected abstract Comparator<T> ordem();

    @Override
    public T inserir(T entidade) {
        entidade.setId(++sequencia);
        dados.put(entidade.getId(), entidade);
        return entidade;
    }

    @Override
    public void atualizar(T entidade) {
        if (!dados.containsKey(entidade.getId())) {
            throw new PersistenciaException("Registro " + entidade.getId() + " não encontrado.", null);
        }
        dados.put(entidade.getId(), entidade);
    }

    @Override
    public void excluir(int id) {
        dados.remove(id);
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return Optional.ofNullable(dados.get(id));
    }

    @Override
    public List<T> listarTodos() {
        List<T> lista = new ArrayList<>(dados.values());
        lista.sort(ordem());
        return lista;
    }
}

package br.com.ekram.repositorio.memoria;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import br.com.ekram.model.Produto;
import br.com.ekram.repositorio.ProdutoRepositorio;

public class ProdutoRepositorioMemoria extends RepositorioMemoria<Produto> implements ProdutoRepositorio {

    @Override
    protected Comparator<Produto> ordem() {
        return Comparator.comparing(Produto::getNome, String.CASE_INSENSITIVE_ORDER);
    }

    @Override
    public List<Produto> listarPorFornecedor(int idFornecedor) {
        return listarTodos().stream()
                .filter(p -> p.possuiFornecedor() && p.getIdFornecedor() == idFornecedor)
                .collect(Collectors.toList());
    }

    @Override
    public void removerVinculoFornecedor(int idFornecedor) {
        listarPorFornecedor(idFornecedor).forEach(p -> p.setIdFornecedor(null));
    }
}

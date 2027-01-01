package br.com.ekram.repositorio;

import java.util.List;
import br.com.ekram.model.Produto;

public interface ProdutoRepositorio extends Repositorio<Produto> {

    List<Produto> listarPorFornecedor(int idFornecedor);

    /** Deixa sem fornecedor os produtos vinculados ao fornecedor informado. */
    void removerVinculoFornecedor(int idFornecedor);
}

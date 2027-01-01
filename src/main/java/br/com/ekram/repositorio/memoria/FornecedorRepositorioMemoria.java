package br.com.ekram.repositorio.memoria;

import java.util.Comparator;
import java.util.Optional;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.repositorio.FornecedorRepositorio;

public class FornecedorRepositorioMemoria extends RepositorioMemoria<Fornecedor> implements FornecedorRepositorio {

    @Override
    protected Comparator<Fornecedor> ordem() {
        return Comparator.comparing(Fornecedor::getRazaoSocial, String.CASE_INSENSITIVE_ORDER);
    }

    @Override
    public Optional<Fornecedor> buscarPorCnpj(String cnpj) {
        return listarTodos().stream().filter(f -> f.getCnpj().equals(cnpj)).findFirst();
    }
}

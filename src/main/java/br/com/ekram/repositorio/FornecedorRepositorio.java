package br.com.ekram.repositorio;

import java.util.Optional;
import br.com.ekram.model.Fornecedor;

public interface FornecedorRepositorio extends Repositorio<Fornecedor> {

    Optional<Fornecedor> buscarPorCnpj(String cnpj);
}

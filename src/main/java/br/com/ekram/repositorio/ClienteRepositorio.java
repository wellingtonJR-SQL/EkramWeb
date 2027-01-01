package br.com.ekram.repositorio;

import java.util.Optional;
import br.com.ekram.model.Cliente;

public interface ClienteRepositorio extends Repositorio<Cliente> {

    Optional<Cliente> buscarPorCpf(String cpf);
}

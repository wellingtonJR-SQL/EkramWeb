package br.com.ekram.repositorio.memoria;

import java.util.Comparator;
import java.util.Optional;
import br.com.ekram.model.Cliente;
import br.com.ekram.repositorio.ClienteRepositorio;

public class ClienteRepositorioMemoria extends RepositorioMemoria<Cliente> implements ClienteRepositorio {

    @Override
    protected Comparator<Cliente> ordem() {
        return Comparator.comparing(Cliente::getNome, String.CASE_INSENSITIVE_ORDER);
    }

    @Override
    public Optional<Cliente> buscarPorCpf(String cpf) {
        return listarTodos().stream().filter(c -> c.getCpf().equals(cpf)).findFirst();
    }
}

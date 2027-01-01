package br.com.ekram.repositorio.memoria;

import br.com.ekram.model.Usuario;
import br.com.ekram.repositorio.UsuarioRepositorio;
import java.util.Comparator;
import java.util.Optional;

public class UsuarioRepositorioMemoria extends RepositorioMemoria<Usuario> implements UsuarioRepositorio {

    @Override
    protected Comparator<Usuario> ordem() {
        return Comparator.comparing(Usuario::getNome, String.CASE_INSENSITIVE_ORDER);
    }

    @Override
    public Optional<Usuario> buscarPorLogin(String login) {
        return listarTodos().stream().filter(u -> u.getLogin().equals(login)).findFirst();
    }
}

package br.com.ekram.repositorio;

import br.com.ekram.model.Usuario;
import java.util.Optional;

public interface UsuarioRepositorio extends Repositorio<Usuario> {

    Optional<Usuario> buscarPorLogin(String login);
}

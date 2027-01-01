package br.com.ekram.repositorio.jdbc;

import br.com.ekram.model.Perfil;
import br.com.ekram.model.Usuario;
import br.com.ekram.repositorio.UsuarioRepositorio;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioRepositorioJdbc extends RepositorioJdbc<Usuario> implements UsuarioRepositorio {

    private static final String[] COLUNAS = {"nome", "login", "senha_hash", "perfil"};

    public UsuarioRepositorioJdbc(FabricaConexao fabrica) {
        super(fabrica);
    }

    @Override protected String tabela() { return "usuarios"; }
    @Override protected String colunaId() { return "id_usuario"; }
    @Override protected String[] colunas() { return COLUNAS; }
    @Override protected String ordenacao() { return "nome"; }

    @Override
    protected void preencher(PreparedStatement ps, Usuario u) throws SQLException {
        ps.setString(1, u.getNome());
        ps.setString(2, u.getLogin());
        ps.setString(3, u.getSenhaHash());
        ps.setString(4, u.getPerfil().name());
    }

    @Override
    protected Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("id_usuario"), rs.getString("nome"), rs.getString("login"),
                rs.getString("senha_hash"), Perfil.valueOf(rs.getString("perfil")));
    }

    @Override
    public Optional<Usuario> buscarPorLogin(String login) {
        return consultar("login=?", login).stream().findFirst();
    }
}

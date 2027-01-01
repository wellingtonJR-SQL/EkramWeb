package br.com.ekram.repositorio.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import br.com.ekram.model.Cliente;
import br.com.ekram.repositorio.ClienteRepositorio;

/** Substitui dao.ClienteDAO do desktop. */
public class ClienteRepositorioJdbc extends RepositorioJdbc<Cliente> implements ClienteRepositorio {

    private static final String[] COLUNAS =
            EnderecoJdbc.juntar(new String[]{"nome", "cpf", "rg", "email", "telefone"});

    public ClienteRepositorioJdbc(FabricaConexao fabrica) {
        super(fabrica);
    }

    @Override protected String tabela() { return "clientes"; }
    @Override protected String colunaId() { return "id_cliente"; }
    @Override protected String[] colunas() { return COLUNAS; }
    @Override protected String ordenacao() { return "nome"; }

    @Override
    protected void preencher(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNome());
        ps.setString(2, c.getCpf());
        ps.setString(3, c.getRg());
        ps.setString(4, c.getEmail());
        ps.setString(5, c.getTelefone());
        EnderecoJdbc.preencher(ps, 6, c.getEndereco());
    }

    @Override
    protected Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id_cliente"), rs.getString("nome"), rs.getString("cpf"),
                rs.getString("rg"), rs.getString("email"), rs.getString("telefone"), EnderecoJdbc.ler(rs));
    }

    @Override
    public Optional<Cliente> buscarPorCpf(String cpf) {
        return consultar("cpf=?", cpf).stream().findFirst();
    }
}

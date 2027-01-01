package br.com.ekram.repositorio.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import br.com.ekram.model.Fornecedor;
import br.com.ekram.repositorio.FornecedorRepositorio;

/** Substitui dao.FornecedorDAO do desktop. */
public class FornecedorRepositorioJdbc extends RepositorioJdbc<Fornecedor> implements FornecedorRepositorio {

    private static final String[] COLUNAS =
            EnderecoJdbc.juntar(new String[]{"razao_social", "nome_fantasia", "cnpj", "email", "telefone"});

    public FornecedorRepositorioJdbc(FabricaConexao fabrica) {
        super(fabrica);
    }

    @Override protected String tabela() { return "fornecedores"; }
    @Override protected String colunaId() { return "id_fornecedor"; }
    @Override protected String[] colunas() { return COLUNAS; }
    @Override protected String ordenacao() { return "razao_social"; }

    @Override
    protected void preencher(PreparedStatement ps, Fornecedor f) throws SQLException {
        ps.setString(1, f.getRazaoSocial());
        ps.setString(2, f.getNomeFantasia());
        ps.setString(3, f.getCnpj());
        ps.setString(4, f.getEmail());
        ps.setString(5, f.getTelefone());
        EnderecoJdbc.preencher(ps, 6, f.getEndereco());
    }

    @Override
    protected Fornecedor mapear(ResultSet rs) throws SQLException {
        return new Fornecedor(rs.getInt("id_fornecedor"), rs.getString("razao_social"),
                rs.getString("nome_fantasia"), rs.getString("cnpj"), rs.getString("email"),
                rs.getString("telefone"), EnderecoJdbc.ler(rs));
    }

    @Override
    public Optional<Fornecedor> buscarPorCnpj(String cnpj) {
        return consultar("cnpj=?", cnpj).stream().findFirst();
    }
}

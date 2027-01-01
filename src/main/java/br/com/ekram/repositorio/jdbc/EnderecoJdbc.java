package br.com.ekram.repositorio.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import br.com.ekram.model.Endereco;

/**
 * Leitura/escrita das 5 colunas de endereço, compartilhada por clientes e fornecedores.
 */
final class EnderecoJdbc {

    static final String[] COLUNAS = {"cep", "logradouro", "bairro", "cidade", "uf"};

    private EnderecoJdbc() {
    }

    /** Preenche a partir do parâmetro {@code inicio}; devolve o próximo índice livre. */
    static int preencher(PreparedStatement ps, int inicio, Endereco e) throws SQLException {
        ps.setString(inicio, e.getCep());
        ps.setString(inicio + 1, e.getLogradouro());
        ps.setString(inicio + 2, e.getBairro());
        ps.setString(inicio + 3, e.getCidade());
        ps.setString(inicio + 4, e.getUf());
        return inicio + 5;
    }

    static Endereco ler(ResultSet rs) throws SQLException {
        return new Endereco(rs.getString("cep"), rs.getString("logradouro"),
                rs.getString("bairro"), rs.getString("cidade"), rs.getString("uf"));
    }

    static String[] juntar(String[] primeiras) {
        String[] todas = new String[primeiras.length + COLUNAS.length];
        System.arraycopy(primeiras, 0, todas, 0, primeiras.length);
        System.arraycopy(COLUNAS, 0, todas, primeiras.length, COLUNAS.length);
        return todas;
    }
}

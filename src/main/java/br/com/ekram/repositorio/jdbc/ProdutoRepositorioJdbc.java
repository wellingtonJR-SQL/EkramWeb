package br.com.ekram.repositorio.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import br.com.ekram.model.Produto;
import br.com.ekram.repositorio.ProdutoRepositorio;

/** Substitui dao.ProdutoDAO do desktop. */
public class ProdutoRepositorioJdbc extends RepositorioJdbc<Produto> implements ProdutoRepositorio {

    private static final String[] COLUNAS = {
        "nome_produto", "fabricante", "descricao", "categoria", "ncm", "quantidade", "valor",
        "peso_bruto", "peso_liquido", "largura", "altura", "observacoes", "id_fornecedor"
    };

    public ProdutoRepositorioJdbc(FabricaConexao fabrica) {
        super(fabrica);
    }

    @Override protected String tabela() { return "produtos"; }
    @Override protected String colunaId() { return "id_produto"; }
    @Override protected String[] colunas() { return COLUNAS; }
    @Override protected String ordenacao() { return "nome_produto"; }

    @Override
    protected void preencher(PreparedStatement ps, Produto p) throws SQLException {
        ps.setString(1, p.getNome());
        ps.setString(2, p.getFabricante());
        ps.setString(3, p.getDescricao());
        ps.setString(4, p.getCategoria());
        ps.setString(5, p.getNcm());
        ps.setInt(6, p.getQuantidade());
        ps.setBigDecimal(7, p.getValor());
        ps.setDouble(8, p.getPesoBruto());
        ps.setDouble(9, p.getPesoLiquido());
        ps.setDouble(10, p.getLargura());
        ps.setDouble(11, p.getAltura());
        ps.setString(12, p.getObservacoes());
        if (p.possuiFornecedor()) {
            ps.setInt(13, p.getIdFornecedor());
        } else {
            ps.setNull(13, Types.INTEGER);
        }
    }

    @Override
    protected Produto mapear(ResultSet rs) throws SQLException {
        return Produto.builder()
                .id(rs.getInt("id_produto"))
                .nome(rs.getString("nome_produto"))
                .fabricante(rs.getString("fabricante"))
                .descricao(rs.getString("descricao"))
                .categoria(rs.getString("categoria"))
                .ncm(rs.getString("ncm"))
                .quantidade(rs.getInt("quantidade"))
                .valor(rs.getBigDecimal("valor"))
                .pesoBruto(rs.getDouble("peso_bruto"))
                .pesoLiquido(rs.getDouble("peso_liquido"))
                .largura(rs.getDouble("largura"))
                .altura(rs.getDouble("altura"))
                .observacoes(rs.getString("observacoes"))
                .idFornecedor(rs.getObject("id_fornecedor", Integer.class))
                .build();
    }

    @Override
    public List<Produto> listarPorFornecedor(int idFornecedor) {
        return consultar("id_fornecedor=?", idFornecedor);
    }

    @Override
    public void removerVinculoFornecedor(int idFornecedor) {
        executar("UPDATE produtos SET id_fornecedor=NULL WHERE id_fornecedor=?", idFornecedor);
    }
}

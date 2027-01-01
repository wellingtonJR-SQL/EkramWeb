package br.com.ekram.repositorio.jdbc;

import br.com.ekram.excecao.PersistenciaException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import br.com.ekram.model.Entidade;
import br.com.ekram.repositorio.Repositorio;

/**
 * Base dos repositórios JDBC (padrão Template Method).
 *
 * O desktop repetia em cada DAO o mesmo roteiro de PreparedStatement, chaves
 * geradas e laço de ResultSet. Aqui o roteiro fica em um só lugar e cada
 * subclasse informa apenas o que muda: SQL, como preencher parâmetros e como
 * mapear uma linha.
 */
public abstract class RepositorioJdbc<T extends Entidade> implements Repositorio<T> {

    protected final FabricaConexao fabrica;

    protected RepositorioJdbc(FabricaConexao fabrica) {
        this.fabrica = fabrica;
    }

    protected abstract String tabela();

    protected abstract String colunaId();

    /** Colunas de dados, sem o id, na ordem usada em preencher(). */
    protected abstract String[] colunas();

    protected abstract String ordenacao();

    /** Preenche os parâmetros 1..n com os dados da entidade (mesma ordem de colunas()). */
    protected abstract void preencher(PreparedStatement ps, T entidade) throws SQLException;

    protected abstract T mapear(ResultSet rs) throws SQLException;

    @Override
    public T inserir(T entidade) {
        String sql = "INSERT INTO " + tabela() + " (" + String.join(", ", colunas()) + ") VALUES ("
                + "?, ".repeat(colunas().length - 1) + "?)";
        try (Connection c = fabrica.abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, entidade);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new PersistenciaException("Banco não retornou o id gerado em " + tabela(), null);
                }
                entidade.setId(rs.getInt(1));
            }
            return entidade;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir em " + tabela() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(T entidade) {
        String sql = "UPDATE " + tabela() + " SET " + String.join("=?, ", colunas()) + "=? WHERE " + colunaId() + "=?";
        try (Connection c = fabrica.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, entidade);
            ps.setInt(colunas().length + 1, entidade.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar " + tabela() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) {
        executar("DELETE FROM " + tabela() + " WHERE " + colunaId() + "=?", id);
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return consultar(colunaId() + "=?", id).stream().findFirst();
    }

    @Override
    public List<T> listarTodos() {
        return consultar(null);
    }

    /** SELECT com colunas explícitas (o desktop usava SELECT *). */
    protected List<T> consultar(String filtro, Object... parametros) {
        String sql = "SELECT " + colunaId() + ", " + String.join(", ", colunas()) + " FROM " + tabela()
                + (filtro == null ? "" : " WHERE " + filtro) + " ORDER BY " + ordenacao();
        List<T> lista = new ArrayList<>();
        try (Connection c = fabrica.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            definir(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar " + tabela() + ": " + e.getMessage(), e);
        }
        return lista;
    }

    protected void executar(String sql, Object... parametros) {
        try (Connection c = fabrica.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            definir(ps, parametros);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao executar comando em " + tabela() + ": " + e.getMessage(), e);
        }
    }

    private static void definir(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            ps.setObject(i + 1, parametros[i]);
        }
    }
}

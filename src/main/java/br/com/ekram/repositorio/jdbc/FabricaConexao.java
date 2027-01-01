package br.com.ekram.repositorio.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Fábrica de conexões (padrão Factory). Os repositórios JDBC dependem desta
 * interface, e não de um DriverManager fixo, o que permite trocar o banco ou
 * usar um pool de conexões na versão web.
 */
@FunctionalInterface
public interface FabricaConexao {

    Connection abrir() throws SQLException;
}

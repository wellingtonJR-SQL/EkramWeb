package br.com.ekram.config;

import br.com.ekram.repositorio.UsuarioRepositorio;
import br.com.ekram.repositorio.jdbc.FabricaConexao;
import br.com.ekram.repositorio.jdbc.UsuarioRepositorioJdbc;
import br.com.ekram.servico.FabricaServicos;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;

/**
 * Persistência em MySQL por JDBC. Usa a ConfiguracaoServidor e os repositórios da
 * Etapa 6; a diferença é que as conexões vêm de um pool e participam das transações
 * do Spring.
 */
@Configuration
@Profile("!memoria")
public class BancoConfig {

    @Bean
    public ConfiguracaoServidor configuracaoServidor() {
        return ConfiguracaoServidor.carregar();
    }

    @Bean
    public DataSource dataSource(ConfiguracaoServidor config) {
        HikariDataSource pool = new HikariDataSource();
        pool.setJdbcUrl(config.getUrl());
        pool.setUsername(config.getUsuario());
        pool.setPassword(config.getSenha());
        return pool;
    }

    @Bean
    public FabricaConexao fabricaConexao(DataSource dataSource) {
        return new TransactionAwareDataSourceProxy(dataSource)::getConnection;
    }

    @Bean
    public FabricaServicos fabricaServicos(FabricaConexao fabricaConexao) {
        return FabricaServicos.jdbc(fabricaConexao);
    }

    @Bean
    public UsuarioRepositorio usuarioRepositorio(FabricaConexao fabricaConexao) {
        return new UsuarioRepositorioJdbc(fabricaConexao);
    }
}

package br.com.ekram.config;

import br.com.ekram.repositorio.UsuarioRepositorio;
import br.com.ekram.repositorio.memoria.UsuarioRepositorioMemoria;
import br.com.ekram.servico.FabricaServicos;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.support.TransactionOperations;

/** Perfil "memoria": roda sem MySQL, para os testes automatizados. Os dados somem ao encerrar. */
@Configuration
@Profile("memoria")
public class MemoriaConfig {

    @Bean
    public FabricaServicos fabricaServicos() {
        return FabricaServicos.emMemoria();
    }

    @Bean
    public UsuarioRepositorio usuarioRepositorio() {
        return new UsuarioRepositorioMemoria();
    }

    @Bean
    public TransactionOperations transacao() {
        return TransactionOperations.withoutTransaction();
    }
}

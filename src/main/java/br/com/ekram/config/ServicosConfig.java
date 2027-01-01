package br.com.ekram.config;

import br.com.ekram.repositorio.UsuarioRepositorio;
import br.com.ekram.servico.ClienteServico;
import br.com.ekram.servico.FabricaServicos;
import br.com.ekram.servico.FornecedorServico;
import br.com.ekram.servico.PainelServico;
import br.com.ekram.servico.ProdutoServico;
import br.com.ekram.servico.RelatorioServico;
import br.com.ekram.servico.ReposicaoServico;
import br.com.ekram.servico.UsuarioServico;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Entrega ao Spring os serviços montados pela FabricaServicos do EKRAM Core. */
@Configuration
public class ServicosConfig {

    @Bean
    public ClienteServico clienteServico(FabricaServicos fabrica) {
        return fabrica.clientes();
    }

    @Bean
    public FornecedorServico fornecedorServico(FabricaServicos fabrica) {
        return fabrica.fornecedores();
    }

    @Bean
    public ProdutoServico produtoServico(FabricaServicos fabrica) {
        return fabrica.produtos();
    }

    @Bean
    public PainelServico painelServico(FabricaServicos fabrica) {
        return fabrica.painel();
    }

    @Bean
    public ReposicaoServico reposicaoServico(ProdutoServico produtos, FornecedorServico fornecedores) {
        return new ReposicaoServico(produtos, fornecedores);
    }

    @Bean
    public RelatorioServico relatorioServico(ProdutoServico produtos, FornecedorServico fornecedores) {
        return new RelatorioServico(produtos, fornecedores);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UsuarioServico usuarioServico(UsuarioRepositorio repositorio, PasswordEncoder codificador) {
        return new UsuarioServico(repositorio, codificador::encode);
    }
}

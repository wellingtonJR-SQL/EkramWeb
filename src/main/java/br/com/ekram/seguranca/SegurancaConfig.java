package br.com.ekram.seguranca;

import br.com.ekram.model.Permissao;
import br.com.ekram.servico.UsuarioServico;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

/**
 * Login e controle de acesso (RF10 e RF11), conferidos no servidor.
 *
 * As páginas redirecionam para o login ou para "Acesso negado"; a API responde
 * 401 ou 403 em JSON.
 */
@Configuration
public class SegurancaConfig {

    @Bean
    public UserDetailsService userDetailsService(UsuarioServico usuarios) {
        return login -> usuarios.buscarPorLogin(login)
                .map(UsuarioConectado::new)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http, UsuarioServico usuarios) throws Exception {
        http
            .authorizeHttpRequests(acesso -> {
                acesso.requestMatchers("/", "/index.html", "/css/**", "/js/**", "/img/**", "/error",
                        "/api/login", "/api/sessao", "/api/demonstracao").permitAll();
                for (Permissao permissao : Permissao.values()) {
                    acesso.requestMatchers(permissao.getEnderecos()).hasAuthority(permissao.name());
                }
                acesso.anyRequest().authenticated();
            })
            .formLogin(login -> login
                .loginPage("/index.html")
                .loginProcessingUrl("/api/login")
                .usernameParameter("login")
                .passwordParameter("senha")
                .successHandler((req, res, autenticacao) -> res.setStatus(HttpStatus.NO_CONTENT.value()))
                // a mesma mensagem para usuário inexistente e senha errada
                .failureHandler((req, res, erro) ->
                    responder(res, HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos.")))
            .logout(sair -> sair
                .logoutUrl("/api/logout")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
            .exceptionHandling(erro -> erro
                .authenticationEntryPoint((req, res, e) -> {
                    if (ehApi(req)) {
                        responder(res, HttpStatus.UNAUTHORIZED, "Entre no sistema para continuar.");
                    } else {
                        res.sendRedirect(req.getContextPath() + "/index.html");
                    }
                })
                .accessDeniedHandler((req, res, e) -> {
                    if (ehApi(req)) {
                        responder(res, HttpStatus.FORBIDDEN, "Seu perfil não tem acesso a esta função.");
                    } else {
                        res.sendRedirect(req.getContextPath() + "/acesso-negado.html");
                    }
                }))
            .csrf(csrf -> csrf.spa())
            .addFilterBefore(new SessaoAtualizadaFilter(usuarios), AuthorizationFilter.class);
        return http.build();
    }

    private static boolean ehApi(HttpServletRequest req) {
        return req.getRequestURI().startsWith(req.getContextPath() + "/api/");
    }

    /** Mesmo formato de erro dos controladores (api.RespostaErro). As mensagens são fixas, sem aspas. */
    private static void responder(HttpServletResponse res, HttpStatus status, String mensagem) throws IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding(StandardCharsets.UTF_8.name());
        res.getWriter().write("{\"erros\":[{\"campo\":null,\"mensagem\":\"" + mensagem + "\"}]}");
    }
}

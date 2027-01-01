package br.com.ekram.seguranca;

import br.com.ekram.servico.UsuarioServico;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Encerra a sessão de quem foi excluído ou teve o perfil ou a senha alterados depois
 * do login. Sem isso, a pessoa continuaria com o acesso antigo até sair do sistema.
 */
public class SessaoAtualizadaFilter extends OncePerRequestFilter {

    private final UsuarioServico usuarios;

    public SessaoAtualizadaFilter(UsuarioServico usuarios) {
        this.usuarios = usuarios;
    }

    /** Estilos, scripts e imagens não precisam da conferência no banco. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().matches(".*\\.(css|js|svg)");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao != null && autenticacao.getPrincipal() instanceof UsuarioConectado conectado
                && usuarios.buscarPorId(conectado.getId()).filter(conectado::continuaIgualA).isEmpty()) {
            SecurityContextHolder.clearContext();
            HttpSession sessao = request.getSession(false);
            if (sessao != null) {
                sessao.invalidate();
            }
        }
        chain.doFilter(request, response);
    }
}

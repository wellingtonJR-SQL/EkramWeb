package br.com.ekram.api;

import br.com.ekram.config.CargaInicial;
import br.com.ekram.model.Perfil;
import br.com.ekram.model.Permissao;
import br.com.ekram.model.Usuario;
import br.com.ekram.seguranca.UsuarioConectado;
import br.com.ekram.servico.UsuarioServico;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Informa às páginas quem está conectado. O login e o logout são do Spring Security. */
@RestController
public class SessaoController {

    private final UsuarioServico usuarios;
    private final boolean demonstracao;

    public SessaoController(UsuarioServico usuarios, @Value("${ekram.demonstracao}") boolean demonstracao) {
        this.usuarios = usuarios;
        this.demonstracao = demonstracao;
    }

    /** Responde 204 (sem conteúdo) quando ninguém está conectado. */
    @GetMapping("/api/sessao")
    public ResponseEntity<Dados> atual(@AuthenticationPrincipal UsuarioConectado conectado) {
        return conectado == null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.of(usuarios.buscarPorId(conectado.getId()).map(Dados::de));
    }

    /** Contas que a tela de entrada oferece no modo de demonstração; fora dele, lista vazia. */
    @GetMapping("/api/demonstracao")
    public List<Conta> contasDeDemonstracao() {
        return !demonstracao ? List.of() : Arrays.stream(Perfil.values())
                .map(p -> new Conta(p.getNome(), p.name().toLowerCase(Locale.ROOT), CargaInicial.SENHA_DEMONSTRACAO))
                .toList();
    }

    public record Dados(int id, String nome, String perfil, List<String> permissoes) {

        static Dados de(Usuario u) {
            return new Dados(u.getId(), u.getNome(), u.getPerfil().getNome(),
                    u.getPerfil().getPermissoes().stream().map(Permissao::getNome).toList());
        }
    }

    public record Conta(String perfil, String login, String senha) {
    }
}

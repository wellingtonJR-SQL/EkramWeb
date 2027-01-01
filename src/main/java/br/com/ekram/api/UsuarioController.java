package br.com.ekram.api;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.model.Perfil;
import br.com.ekram.model.Usuario;
import br.com.ekram.seguranca.UsuarioConectado;
import br.com.ekram.servico.UsuarioServico;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioServico servico;

    public UsuarioController(UsuarioServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<Dados> listar() {
        return servico.listarTodos().stream().map(Dados::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dados cadastrar(@RequestBody Pedido p, @AuthenticationPrincipal UsuarioConectado conectado) {
        return Dados.de(servico.cadastrar(p.nome(), p.login(), p.senha(), p.perfilOuNulo(), responsavel(conectado)));
    }

    @PutMapping("/{id}")
    public Dados atualizar(@PathVariable int id, @RequestBody Pedido p,
                           @AuthenticationPrincipal UsuarioConectado conectado) {
        return Dados.de(servico.atualizar(id, p.nome(), p.login(), p.senha(), p.perfilOuNulo(),
                responsavel(conectado)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable int id, @AuthenticationPrincipal UsuarioConectado conectado) {
        servico.excluir(id, responsavel(conectado));
    }

    private Usuario responsavel(UsuarioConectado conectado) {
        return servico.buscarPorId(conectado.getId())
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
    }

    /** O que a API devolve: sem senha e sem hash. */
    public record Dados(int id, String nome, String login, String perfil) {

        static Dados de(Usuario u) {
            return new Dados(u.getId(), u.getNome(), u.getLogin(), u.getPerfil().getNome());
        }
    }

    public record Pedido(String nome, String login, String perfil, String senha) {

        Perfil perfilOuNulo() {
            return Perfil.porNome(perfil).orElse(null);
        }
    }
}

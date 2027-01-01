package br.com.ekram.servico;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.excecao.RegraNegocioException;
import br.com.ekram.excecao.ValidacaoException;
import br.com.ekram.model.Perfil;
import br.com.ekram.model.Usuario;
import br.com.ekram.repositorio.UsuarioRepositorio;
import br.com.ekram.util.Formatador;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * Regras de negócio de usuários.
 *
 * Recebe pronta a função que gera o hash da senha, por isso não depende do Spring.
 */
public class UsuarioServico {

    private static final int SENHA_MINIMA = 8;
    /** O BCrypt só considera os primeiros 72 bytes. */
    private static final int SENHA_MAXIMA_BYTES = 72;

    private final UsuarioRepositorio repositorio;
    private final UnaryOperator<String> gerarHash;

    public UsuarioServico(UsuarioRepositorio repositorio, UnaryOperator<String> gerarHash) {
        this.repositorio = repositorio;
        this.gerarHash = gerarHash;
    }

    /** Cadastro feito pelo próprio sistema (primeiro acesso), sem um usuário responsável. */
    public Usuario cadastrarInicial(String nome, String login, String senha, Perfil perfil) {
        return repositorio.inserir(preparar(0, nome, login, senha, perfil, null));
    }

    public Usuario cadastrar(String nome, String login, String senha, Perfil perfil, Usuario responsavel) {
        exigirAutoridadeSobre(perfil, responsavel);
        return repositorio.inserir(preparar(0, nome, login, senha, perfil, null));
    }

    /** Senha vazia mantém a atual. */
    public Usuario atualizar(int id, String nome, String login, String senha, Perfil perfil, Usuario responsavel) {
        Usuario atual = exigirExistente(id);
        exigirAutoridadeSobre(atual.getPerfil(), responsavel);
        exigirAutoridadeSobre(perfil, responsavel);
        if (perfil != Perfil.MASTER && ehUnicoMaster(atual)) {
            throw new RegraNegocioException("O sistema precisa de pelo menos um usuário Master.", "perfil");
        }
        Usuario usuario = preparar(id, nome, login, senha, perfil, atual);
        repositorio.atualizar(usuario);
        return usuario;
    }

    public void excluir(int id, Usuario responsavel) {
        Usuario usuario = exigirExistente(id);
        exigirAutoridadeSobre(usuario.getPerfil(), responsavel);
        if (responsavel.getId() == id) {
            throw new RegraNegocioException("Você não pode excluir o próprio usuário.");
        }
        repositorio.excluir(id);
    }

    public Optional<Usuario> buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    /** O login não diferencia maiúsculas nem espaços nas pontas. */
    public Optional<Usuario> buscarPorLogin(String login) {
        return repositorio.buscarPorLogin(normalizarLogin(login));
    }

    public List<Usuario> listarTodos() {
        return repositorio.listarTodos();
    }

    public int contar() {
        return repositorio.contar();
    }

    private Usuario preparar(int id, String nome, String login, String senha, Perfil perfil, Usuario atual) {
        String nomeLimpo = NormalizadorCadastro.texto(nome);
        String loginLimpo = normalizarLogin(login);
        boolean manterSenha = atual != null && (senha == null || senha.isEmpty());

        List<String> erros = new ArrayList<>();
        if (nomeLimpo.isEmpty()) {
            erros.add("Nome é obrigatório.");
        }
        if (!loginLimpo.matches("[a-z0-9._-]{3,30}")) {
            erros.add("O usuário deve ter de 3 a 30 letras ou números, sem espaços nem acentos.");
        }
        if (perfil == null) {
            erros.add("Escolha um perfil.");
        }
        if (!manterSenha) {
            if (senha == null || senha.length() < SENHA_MINIMA) {
                erros.add("A senha deve ter pelo menos " + SENHA_MINIMA + " caracteres.");
            } else if (senha.getBytes(StandardCharsets.UTF_8).length > SENHA_MAXIMA_BYTES) {
                erros.add("A senha é longa demais.");
            }
        }
        if (!erros.isEmpty()) {
            throw new ValidacaoException(erros);
        }
        repositorio.buscarPorLogin(loginLimpo).filter(u -> u.getId() != id).ifPresent(u -> {
            throw new RegraNegocioException("Este usuário já existe. Escolha outro.", "login");
        });
        String hash = manterSenha ? atual.getSenhaHash() : gerarHash.apply(senha);
        return new Usuario(id, nomeLimpo, loginLimpo, hash, perfil);
    }

    /** Só um Master pode criar, alterar ou excluir outro Master. */
    private static void exigirAutoridadeSobre(Perfil perfil, Usuario responsavel) {
        if (perfil == Perfil.MASTER && responsavel.getPerfil() != Perfil.MASTER) {
            throw new RegraNegocioException("Somente um Master pode alterar usuários Master.");
        }
    }

    private boolean ehUnicoMaster(Usuario usuario) {
        return usuario.getPerfil() == Perfil.MASTER
                && repositorio.listarTodos().stream().filter(u -> u.getPerfil() == Perfil.MASTER).count() == 1;
    }

    private Usuario exigirExistente(int id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuário " + id + " não encontrado."));
    }

    private static String normalizarLogin(String login) {
        return Formatador.limpar(login).toLowerCase(Locale.ROOT);
    }
}

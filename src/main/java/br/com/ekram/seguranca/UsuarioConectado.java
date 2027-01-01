package br.com.ekram.seguranca;

import br.com.ekram.model.Permissao;
import br.com.ekram.model.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Usuário do EKRAM no formato do Spring Security. Cada permissão do perfil vira uma autoridade. */
public class UsuarioConectado implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String login;
    private final String senhaHash;
    private final String perfil;
    private final List<SimpleGrantedAuthority> autoridades;

    public UsuarioConectado(Usuario usuario) {
        this.id = usuario.getId();
        this.login = usuario.getLogin();
        this.senhaHash = usuario.getSenhaHash();
        this.perfil = usuario.getPerfil().name();
        this.autoridades = usuario.getPerfil().getPermissoes().stream()
                .map(Permissao::name).map(SimpleGrantedAuthority::new).toList();
    }

    /** Falso se, depois do login, o perfil ou a senha mudou. */
    public boolean continuaIgualA(Usuario atual) {
        return perfil.equals(atual.getPerfil().name()) && senhaHash.equals(atual.getSenhaHash());
    }

    public int getId() { return id; }

    @Override public String getUsername() { return login; }
    @Override public String getPassword() { return senhaHash; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return autoridades; }
}

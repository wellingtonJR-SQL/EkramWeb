package br.com.ekram.model;

/** Usuário do sistema. Guarda só o hash da senha, nunca a senha digitada. */
public class Usuario implements Entidade {

    private int id;
    private String nome;
    private String login;
    private String senhaHash;
    private Perfil perfil;

    public Usuario() {
    }

    public Usuario(int id, String nome, String login, String senhaHash, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.login = login;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }

    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    @Override
    public String toString() {
        return "Usuario[" + id + "] " + login;
    }
}

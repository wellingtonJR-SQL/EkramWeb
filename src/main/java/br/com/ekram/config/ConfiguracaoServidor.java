package br.com.ekram.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Lê o bloco "server" do arquivo server.properties (dados de conexão com o MySQL).
 *
 * No desktop, URL, usuário e SENHA estavam fixos no código-fonte de db/Conexao.java
 * (code smell "Hard-coded credentials"), o que obrigava a recompilar para trocar de
 * ambiente e expunha a senha no GitHub. Agora:
 *   1. server.properties fica fora do Git (.gitignore); o repositório só tem o modelo
 *      server.properties.example;
 *   2. variáveis de ambiente (EKRAM_DB_SENHA etc.) têm prioridade sobre o arquivo,
 *      o que facilita a implantação da versão web em um servidor.
 */
public class ConfiguracaoServidor {

    public static final String ARQUIVO_PADRAO = "server.properties";

    private final String host;
    private final int porta;
    private final String banco;
    private final String usuario;
    private final String senha;
    private final String parametros;

    public ConfiguracaoServidor(Properties p) {
        this.host = valor(p, "server.host", "EKRAM_DB_HOST", "localhost");
        this.porta = Integer.parseInt(valor(p, "server.porta", "EKRAM_DB_PORTA", "3306"));
        this.banco = valor(p, "server.banco", "EKRAM_DB_BANCO", "ekram_web");
        this.usuario = valor(p, "server.usuario", "EKRAM_DB_USUARIO", "root");
        this.senha = valor(p, "server.senha", "EKRAM_DB_SENHA", "");
        this.parametros = valor(p, "server.parametros", "EKRAM_DB_PARAMETROS",
                "createDatabaseIfNotExist=true&useSSL=false&connectionTimeZone=America/Sao_Paulo&allowPublicKeyRetrieval=true");
    }

    /** Carrega o arquivo informado; se não existir, procura no classpath; senão usa os padrões. */
    public static ConfiguracaoServidor carregar(Path arquivo) {
        Properties p = new Properties();
        try {
            if (Files.exists(arquivo)) {
                try (Reader r = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
                    p.load(r);
                }
            } else {
                try (InputStream in = ConfiguracaoServidor.class.getResourceAsStream("/" + ARQUIVO_PADRAO)) {
                    if (in != null) {
                        p.load(in);
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler " + arquivo, e);
        }
        return new ConfiguracaoServidor(p);
    }

    public static ConfiguracaoServidor carregar() {
        return carregar(Path.of(ARQUIVO_PADRAO));
    }

    private static String valor(Properties p, String chave, String variavelAmbiente, String padrao) {
        String env = System.getenv(variavelAmbiente);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return p.getProperty(chave, padrao).trim();
    }

    public String getUrl() {
        return "jdbc:mysql://" + host + ":" + porta + "/" + banco + (parametros.isEmpty() ? "" : "?" + parametros);
    }

    public String getBanco() { return banco; }
    public String getUsuario() { return usuario; }
    public String getSenha() { return senha; }
    public boolean possuiSenha() { return !senha.isEmpty(); }

    /** Nunca exibe a senha (evita vazamento em logs). */
    @Override
    public String toString() {
        return "server[url=" + getUrl() + ", usuario=" + usuario + ", senha=" + (possuiSenha() ? "****" : "(vazia)") + "]";
    }
}

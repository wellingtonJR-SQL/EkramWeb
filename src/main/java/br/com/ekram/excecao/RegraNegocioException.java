package br.com.ekram.excecao;

/**
 * Violação de regra de negócio (ex.: CPF duplicado, registro inexistente).
 */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String campo;

    public RegraNegocioException(String mensagem) {
        this(mensagem, null);
    }

    /** Informa também o campo do formulário que causou o erro (ex.: "cpf"). */
    public RegraNegocioException(String mensagem, String campo) {
        super(mensagem);
        this.campo = campo;
    }

    /** Campo que causou o erro, ou nulo quando o erro não é de um campo. */
    public String getCampo() {
        return campo;
    }
}

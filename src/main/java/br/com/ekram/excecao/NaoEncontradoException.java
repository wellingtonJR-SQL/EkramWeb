package br.com.ekram.excecao;

/** O registro pedido não existe (na API, resposta 404). */
public class NaoEncontradoException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}

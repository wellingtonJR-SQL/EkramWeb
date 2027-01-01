package br.com.ekram.excecao;

import java.util.Collections;
import java.util.List;

/**
 * Lançada quando os dados de uma entidade não passam na validação.
 * Carrega a lista de mensagens para que qualquer interface (Swing, web, API) as exiba.
 */
public class ValidacaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final List<String> erros;

    public ValidacaoException(List<String> erros) {
        super(String.join("; ", erros));
        this.erros = Collections.unmodifiableList(erros);
    }

    public List<String> getErros() {
        return erros;
    }
}

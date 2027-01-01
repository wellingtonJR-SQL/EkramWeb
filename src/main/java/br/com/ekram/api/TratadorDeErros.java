package br.com.ekram.api;

import br.com.ekram.excecao.NaoEncontradoException;
import br.com.ekram.excecao.PersistenciaException;
import br.com.ekram.excecao.RegraNegocioException;
import br.com.ekram.excecao.ValidacaoException;
import java.sql.DataTruncation;
import java.sql.SQLIntegrityConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Transforma as exceções do EKRAM Core em respostas HTTP. */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger LOG = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespostaErro dadosInvalidos(ValidacaoException e) {
        return RespostaErro.de(e.getErros());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public RespostaErro naoEncontrado(NaoEncontradoException e) {
        return RespostaErro.de(null, e.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public RespostaErro regraDeNegocio(RegraNegocioException e) {
        return RespostaErro.de(e.getCampo(), e.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespostaErro formatoInvalido(Exception e) {
        return RespostaErro.de(null, "Os dados enviados estão em um formato inválido.");
    }

    /** O texto do erro do banco vai só para o log, nunca para a tela. */
    @ExceptionHandler
    public ResponseEntity<RespostaErro> bancoDeDados(PersistenciaException e) {
        if (e.getCause() instanceof DataTruncation) {
            return ResponseEntity.badRequest()
                    .body(RespostaErro.de(null, "Um dos campos passou do tamanho permitido."));
        }
        if (e.getCause() instanceof SQLIntegrityConstraintViolationException) {
            // duas pessoas gravaram ao mesmo tempo e o UNIQUE do banco barrou a segunda
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(RespostaErro.de(null, "Outro cadastro acabou de usar estes dados. Atualize a página."));
        }
        LOG.error("Falha no banco de dados", e);
        return ResponseEntity.internalServerError()
                .body(RespostaErro.de(null, "Não foi possível acessar o banco de dados. Tente de novo."));
    }
}

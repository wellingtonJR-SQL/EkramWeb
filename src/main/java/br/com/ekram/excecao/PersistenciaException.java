package br.com.ekram.excecao;

/**
 * Falha de acesso a dados. Substitui as caixas JOptionPane que a antiga classe
 * Conexao exibia: a camada de dados agora só informa o erro, e quem decide
 * como mostrá-lo é a interface (desktop ou web).
 */
public class PersistenciaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}

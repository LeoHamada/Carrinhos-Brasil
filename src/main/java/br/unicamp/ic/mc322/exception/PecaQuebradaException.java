package br.unicamp.ic.mc322.exception;

/**
 * @author Júlio
 */
public class PecaQuebradaException extends Exception {

    /**
     * @param mensagem texto explicando o que aconteceu
     */
    public PecaQuebradaException(String mensagem) {
        super(mensagem);
    }
}
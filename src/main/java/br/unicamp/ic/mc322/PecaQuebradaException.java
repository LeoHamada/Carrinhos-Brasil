package br.unicamp.ic.mc322.corrida;

/**
 * @author Júlio Marcos Tomaz Gomes Prudencio
 */
public class PecaQuebradaException extends Exception {

    /**
     * @param mensagem texto explicando o que aconteceu
     */
    public PecaQuebradaException(String mensagem) {
        super(mensagem);
    }
}
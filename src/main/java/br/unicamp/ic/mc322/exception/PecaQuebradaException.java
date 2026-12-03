package br.unicamp.ic.mc322.exception;

/**
 * Exceção checada lançada ao tentar iniciar uma corrida de campeonato
 * com ao menos um componente do veículo quebrado (durabilidade zerada).
 *
 * @author Júlio
 */
public class PecaQuebradaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com uma mensagem descrevendo o impedimento da largada.
     *
     * @param mensagem Texto explicando o motivo da recusa da largada.
     */
    public PecaQuebradaException(String mensagem) {
        super(mensagem);
    }
}
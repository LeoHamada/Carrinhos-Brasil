package br.unicamp.ic.mc322;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import br.unicamp.ic.mc322.exception.PecaQuebradaException;

/**
 * Testes da exceção PecaQuebradaException.
 *
 * @author Julio
 */
class PecaQuebradaExceptionTest {

    @Test
    void guardaAMensagemRecebida() {
        PecaQuebradaException e = new PecaQuebradaException("Peca quebrada");
        assertEquals("Peca quebrada", e.getMessage());
    }

    @Test
    void podeSerLancadaECapturada() {
        PecaQuebradaException capturada = assertThrows(PecaQuebradaException.class, () -> {
            throw new PecaQuebradaException("Repare o veiculo");
        });
        assertEquals("Repare o veiculo", capturada.getMessage());
    }
}
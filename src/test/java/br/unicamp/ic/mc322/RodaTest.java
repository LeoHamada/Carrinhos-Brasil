package br.unicamp.ic.mc322;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import br.unicamp.ic.mc322.model.*;

/**
 * Testes unitários para {@link Roda}.
 *
 * @author Leonardo Hamada
 */
class RodaTest {

    @Test
    void deveCriarRodaComPesoPadraoEDesempenhoCorreto() {
        Roda roda = new Roda("Roda Esportiva", "Slick", 17, 900, 2);

        assertEquals("Slick", roda.getTipoPneu());
        assertEquals(17, roda.getAro());
        assertEquals(12.0, roda.getPeso(), 1e-6);
        assertEquals(2.0, roda.getVelocidadeMaxima(), 1e-6);
        assertEquals(2.0, roda.getAceleracao(), 1e-6);
        assertEquals(9.0, roda.getDirigibilidade(), 1e-6);
        assertEquals(13.0, roda.getAderencia(), 1e-6);
        assertEquals(5.0, roda.getEstabilidade(), 1e-6);
    }

    @Test
    void deveCriarRodaComPesoPersonalizado() {
        Roda roda = new Roda("Roda Forjada", "Semi-Slick", 18, 1800, 4, 8.5);
        assertEquals(8.5, roda.getPeso(), 1e-6);
    }

    @Test
    void deveLancarExcecaoParaTipoPneuOuAroInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Roda("Roda", null, 15, 500, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Roda("Roda", "   ", 15, 500, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Roda("Roda", "Rua", 0, 500, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Roda("Roda", "Rua", -14, 500, 1));
    }

    @Test
    void deveAplicarMelhoriaSemAlterarAroOuTipoPneu() {
        Roda roda = new Roda("Roda", "Slick", 17, 900, 2);
        double aderenciaAntes = roda.getAderencia();

        roda.aplicarMelhoria();

        assertEquals(1, roda.getNivelMelhoria());
        assertEquals(17, roda.getAro());
        assertEquals("Slick", roda.getTipoPneu());
        assertEquals(aderenciaAntes * 1.05, roda.getAderencia(), 1e-6);
    }
}

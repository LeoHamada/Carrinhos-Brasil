package br.unicamp.ic.mc322;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import br.unicamp.ic.mc322.model.*;

/**
 * Testes unitários para {@link Suspensao}.
 *
 * @author Leonardo Hamada
 */
class SuspensaoTest {

    @Test
    void deveCriarSuspensaoComValoresPadraoEDesempenhoCorreto() {
        Suspensao susp = new Suspensao("Suspensão Rally", 10.0, 1100, 2);

        assertEquals(10.0, susp.getRigidez(), 1e-6);
        assertEquals(15.0, susp.getAlturaSolo(), 1e-6);
        assertEquals(18.0, susp.getPeso(), 1e-6);
        assertEquals(1.0, susp.getVelocidadeMaxima(), 1e-6);
        assertEquals(3.0, susp.getAceleracao(), 1e-6);
        assertEquals(12.0, susp.getDirigibilidade(), 1e-6);
        assertEquals(7.0, susp.getAderencia(), 1e-6);
        assertEquals(13.0, susp.getEstabilidade(), 1e-6);
    }

    @Test
    void deveCriarSuspensaoComAlturaEPesoPersonalizados() {
        Suspensao susp = new Suspensao("Coilover", 20.0, 8.5, 2400, 4, 14.0);

        assertEquals(20.0, susp.getRigidez(), 1e-6);
        assertEquals(8.5, susp.getAlturaSolo(), 1e-6);
        assertEquals(14.0, susp.getPeso(), 1e-6);
    }

    @Test
    void deveLancarExcecaoParaRigidezOuAlturaInvalidas() {
        assertThrows(IllegalArgumentException.class,
                () -> new Suspensao("Susp", 0.0, 10.0, 500, 1, 15.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Suspensao("Susp", -5.0, 10.0, 500, 1, 15.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Suspensao("Susp", 10.0, -1.0, 500, 1, 15.0));
    }

    @Test
    void deveAplicarMelhoriaAumentandoRigidezEMantendoAltura() {
        Suspensao susp = new Suspensao("Coilover", 10.0, 12.0, 1500, 2, 16.0);
        double estabilidadeAntes = susp.getEstabilidade();

        susp.aplicarMelhoria();

        assertEquals(1, susp.getNivelMelhoria());
        assertEquals(10.7, susp.getRigidez(), 1e-6);
        assertEquals(12.0, susp.getAlturaSolo(), 1e-6);
        assertEquals(estabilidadeAntes * 1.05, susp.getEstabilidade(), 1e-6);
    }
}
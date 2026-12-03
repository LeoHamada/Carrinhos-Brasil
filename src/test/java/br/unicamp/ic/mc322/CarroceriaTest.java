package br.unicamp.ic.mc322;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import br.unicamp.ic.mc322.model.*;

/**
 * Testes unitários para {@link Carroceria}.
 *
 * @author Leonardo Hamada
 */
class CarroceriaTest {

    @Test
    void deveCriarCarroceriaComAerodinamicaPadrao() {
        Carroceria carroceria = new Carroceria("Carroceria Street", "Opala", 1200, 1, 300.0);

        assertEquals("Opala", carroceria.getModeloBrasileiro());
        assertEquals(1.0, carroceria.getAerodinamica(), 1e-6);
        assertEquals(9.0, carroceria.getVelocidadeMaxima(), 1e-6);
        assertEquals(2.0, carroceria.getAceleracao(), 1e-6);
        assertEquals(7.0, carroceria.getDirigibilidade(), 1e-6);
        assertEquals(2.0, carroceria.getAderencia(), 1e-6);
        assertEquals(7.0, carroceria.getEstabilidade(), 1e-6);
    }

    @Test
    void deveCriarCarroceriaComAerodinamicaPersonalizada() {
        Carroceria carroceria = new Carroceria("Carroceria Aero", "Gol GTi", 2.5, 2500, 3, 250.0);

        assertEquals("Gol GTi", carroceria.getModeloBrasileiro());
        assertEquals(2.5, carroceria.getAerodinamica(), 1e-6);
        assertEquals(15.0, carroceria.getVelocidadeMaxima(), 1e-6);
        assertEquals(10.0, carroceria.getDirigibilidade(), 1e-6);
    }

    @Test
    void deveLancarExcecaoParaModeloOuAerodinamicaInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Carroceria("Aero", null, 1.0, 1000, 1, 200.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Carroceria("Aero", "  ", 1.0, 1000, 1, 200.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Carroceria("Aero", "Uno", -0.5, 1000, 1, 200.0));
    }

    @Test
    void deveAplicarMelhoriaAumentandoDesempenhoEAerodinamica() {
        Carroceria carroceria = new Carroceria("Carroceria", "Maverick", 2.0, 2000, 2, 280.0);
        double velAntes = carroceria.getVelocidadeMaxima();

        carroceria.aplicarMelhoria();

        assertEquals(1, carroceria.getNivelMelhoria());
        assertEquals(2.16, carroceria.getAerodinamica(), 1e-6);
        assertEquals(velAntes * 1.05, carroceria.getVelocidadeMaxima(), 1e-6);
    }
}

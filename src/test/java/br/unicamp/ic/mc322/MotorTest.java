package br.unicamp.ic.mc322;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import br.unicamp.ic.mc322.model.*;

/**
 * Testes unitários para {@link Motor}.
 *
 * @author Leonardo Hamada
 */
class MotorTest {

    @Test
    void deveCriarMotorComTorquePadraoEDesempenhoCorreto() {
        Motor motor = new Motor("AP 1.8", 100, 1500, 1, 120.0);

        assertEquals(100, motor.getPotenciaCv());
        assertEquals(75.0, motor.getTorque(), 1e-6);
        assertEquals(55.0, motor.getVelocidadeMaxima(), 1e-6);
        assertEquals(65.0, motor.getAceleracao(), 1e-6);
        assertEquals(1.0, motor.getDirigibilidade(), 1e-6);
        assertEquals(1.0, motor.getAderencia(), 1e-6);
        assertEquals(2.0, motor.getEstabilidade(), 1e-6);
    }

    @Test
    void deveCriarMotorComTorqueExplicito() {
        Motor motor = new Motor("V8 Turbo", 300, 420.5, 8000, 5, 190.0);

        assertEquals(300, motor.getPotenciaCv());
        assertEquals(420.5, motor.getTorque(), 1e-6);
    }

    @Test
    void deveLancarExcecaoParaPotenciaOuTorqueNaoPositivos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Motor("Motor", 0, 50.0, 1000, 1, 100.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Motor("Motor", -10, 50.0, 1000, 1, 100.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Motor("Motor", 100, 0.0, 1000, 1, 100.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Motor("Motor", 100, -5.0, 1000, 1, 100.0));
    }

    @Test
    void deveAplicarMelhoriaAumentandoPotenciaArredondadaETorque() {
        Motor motor = new Motor("AP 2.0", 101, 100.0, 2000, 2, 130.0);
        double acelAntes = motor.getAceleracao();

        motor.aplicarMelhoria();

        assertEquals(1, motor.getNivelMelhoria());
        assertEquals(110, motor.getPotenciaCv()); // ceil(101 * 1.08) = ceil(109.08) = 110
        assertEquals(108.0, motor.getTorque(), 1e-6);
        assertEquals(acelAntes * 1.05, motor.getAceleracao(), 1e-6);
    }
}
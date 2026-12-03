package br.unicamp.ic.mc322;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import br.unicamp.ic.mc322.model.*;

/**
 * Testes unitários para {@link Veiculo}.
 *
 * @author Leonardo Hamada
 */
class VeiculoTest {

    private Carroceria carroceria;
    private Motor motor;
    private Roda roda;
    private Suspensao suspensao;
    private Veiculo veiculo;

    @BeforeEach
    void setUp() {
        // Pesos escolhidos para somarem exatamente 100.0 -> fatorPeso = 100 / (100 + 100) = 0.5
        carroceria = new Carroceria("Chassi Leve", "Gol", 1.0, 1000, 1, 50.0);
        motor = new Motor("Motor 1.6", 100, 1500, 1, 20.0);
        roda = new Roda("Roda Liga", "Slick", 17, 800, 1, 12.0);
        suspensao = new Suspensao("Suspensão Sport", 10.0, 15.0, 900, 1, 18.0);
        veiculo = new Veiculo(carroceria, motor, roda, suspensao);
    }

    @Test
    void deveCalcularDesempenhoTotalComFatorDePeso() {
        assertEquals(100.0, veiculo.getPesoTotal(), 1e-6);
        // Velocidade soma = 9 + 55 + 2 + 1 = 67 -> * 0.5 = 33.5
        assertEquals(33.5, veiculo.getVelocidadeMaximaTotal(), 1e-6);
        // Aceleração soma = 2 + 65 + 2 + 3 = 72 -> * 0.5 = 36.0
        assertEquals(36.0, veiculo.getAceleracaoTotal(), 1e-6);
        // Demais atributos são soma direta
        assertEquals(29.0, veiculo.getDirigibilidadeTotal(), 1e-6);
        assertEquals(23.0, veiculo.getAderenciaTotal(), 1e-6);
        assertEquals(27.0, veiculo.getEstabilidadeTotal(), 1e-6);
    }

    @Test
    void deveLancarExcecaoSeQualquerComponenteForNuloNoConstrutor() {
        assertThrows(IllegalArgumentException.class, () -> new Veiculo(null, motor, roda, suspensao));
        assertThrows(IllegalArgumentException.class, () -> new Veiculo(carroceria, null, roda, suspensao));
        assertThrows(IllegalArgumentException.class, () -> new Veiculo(carroceria, motor, null, suspensao));
        assertThrows(IllegalArgumentException.class, () -> new Veiculo(carroceria, motor, roda, null));
    }

    @Test
    void deveTrocarComponentesERecalcularDesempenho() {
        Carroceria novaCarroceria = new Carroceria("Chassi Carbono", "Puma", 3.0, 3000, 3, 30.0);
        Motor novoMotor = new Motor("Motor 2.0", 200, 4000, 3, 25.0);
        Roda novaRoda = new Roda("Roda Pro", "Slick Pro", 18, 1500, 2, 10.0);
        Suspensao novaSusp = new Suspensao("Coilover", 15.0, 10.0, 2000, 2, 15.0);

        double velocidadeAntes = veiculo.getVelocidadeMaximaTotal();

        veiculo.trocarCarroceria(novaCarroceria);
        veiculo.trocarMotor(novoMotor);
        veiculo.trocarRoda(novaRoda);
        veiculo.trocarSuspensao(novaSusp);

        assertSame(novaCarroceria, veiculo.getCarroceria());
        assertSame(novoMotor, veiculo.getMotor());
        assertSame(novaRoda, veiculo.getRoda());
        assertSame(novaSusp, veiculo.getSuspensao());
        assertEquals(80.0, veiculo.getPesoTotal(), 1e-6);
        assertTrue(veiculo.getVelocidadeMaximaTotal() > velocidadeAntes);
    }

    @Test
    void deveLancarExcecaoAoTrocarPorComponenteNulo() {
        assertThrows(IllegalArgumentException.class, () -> veiculo.trocarCarroceria(null));
        assertThrows(IllegalArgumentException.class, () -> veiculo.trocarMotor(null));
        assertThrows(IllegalArgumentException.class, () -> veiculo.trocarRoda(null));
        assertThrows(IllegalArgumentException.class, () -> veiculo.trocarSuspensao(null));
    }

    @Test
    void deveAplicarDesgasteDeCorridaEmTodasAsPecas() {
        veiculo.aplicarDesgasteCorrida(2.0); // 5.0 * 2.0 = 10.0 de desgaste

        assertEquals(90.0, carroceria.getDurabilidade(), 1e-6);
        assertEquals(90.0, motor.getDurabilidade(), 1e-6);
        assertEquals(90.0, roda.getDurabilidade(), 1e-6);
        assertEquals(90.0, suspensao.getDurabilidade(), 1e-6);
    }

    @Test
    void deveLancarExcecaoParaFatorDePistaNegativo() {
        assertThrows(IllegalArgumentException.class, () -> veiculo.aplicarDesgasteCorrida(-0.5));
    }

    @Test
    void deveIdentificarQuandoHaPecaQuebrada() {
        assertFalse(veiculo.temPecaQuebrada());

        roda.desgastar(100.0);
        assertTrue(veiculo.temPecaQuebrada());

        roda.reparar();
        assertFalse(veiculo.temPecaQuebrada());
    }

    @Test
    void deveVerificarSePossuiComponentePorInstancia() {
        Motor outroMotor = new Motor("Motor 1.6", 100, 1500, 1, 20.0);

        assertTrue(veiculo.possuiComponente(carroceria));
        assertTrue(veiculo.possuiComponente(motor));
        assertTrue(veiculo.possuiComponente(roda));
        assertTrue(veiculo.possuiComponente(suspensao));
        assertFalse(veiculo.possuiComponente(outroMotor));
        assertFalse(veiculo.possuiComponente(null));
    }
}
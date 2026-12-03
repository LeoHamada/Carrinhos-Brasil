package br.unicamp.ic.mc322.race;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unicamp.ic.mc322.exception.PecaQuebradaException;
import br.unicamp.ic.mc322.race.CorridaTreino;
import br.unicamp.ic.mc322.race.Pista;
import br.unicamp.ic.mc322.race.TipoTerreno;
import br.unicamp.ic.mc322.model.*;

/**
 * Testes da CorridaTreino (e do comportamento base herdado da Corrida).
 * Dependem de Jogador e Veiculo, que sao de outros integrantes do grupo.
 *
 * @author Julio
 */
class CorridaTreinoTest {

    private static final double DELTA = 1e-9;
    private static final String NOME_PISTA = "Pista Teste";

    private Motor motor;
    private Jogador jogador;
    private Pista pista;
    private CorridaTreino treino;

    @BeforeEach
    void preparar() {
        Carroceria carroceria = new Carroceria("Carroceria Teste", "Fusca", 100, 1, 800.0);
        motor = new Motor("Motor Teste", 80, 100, 1, 150.0);
        Roda roda = new Roda("Roda Teste", "Comum", 15, 100, 1);
        Suspensao suspensao = new Suspensao("Suspensao Teste", 1.0, 100, 1);
        Veiculo veiculo = new Veiculo(carroceria, motor, roda, suspensao);
        veiculo.calcularDesempenho();

        jogador = new Jogador("Teste", veiculo);
        pista = new Pista(NOME_PISTA, TipoTerreno.ASFALTO, 1000.0, 2);
        treino = new CorridaTreino(pista, jogador);
    }

    /** Simula um treino completo com o tempo informado, sem rodar a fisica. */
    private void simularTreinoCompleto(double tempo) throws PecaQuebradaException {
        treino.iniciarCorrida();
        treino.tempoDecorrido = tempo;
        treino.voltasCompletas.put(jogador, pista.getNumeroVoltas());
    }

    // ---------- comportamento base (Corrida) ----------

    @Test
    void corridaComecaParada() {
        assertFalse(treino.isEmAndamento());
        assertEquals(0.0, treino.getTempoDecorrido(), DELTA);
        assertEquals(1, treino.getPilotos().size());
        assertSame(pista, treino.getPista());
    }

    @Test
    void fisicaNaoFazNadaAntesDeIniciar() {
        treino.atualizarFisica(0.5);
        assertEquals(0.0, treino.getTempoDecorrido(), DELTA);
    }

    @Test
    void iniciarColocaOJogadorNaLargada() throws PecaQuebradaException {
        treino.iniciarCorrida();
        double[] largada = pista.getWaypoints().get(0);
        assertTrue(treino.isEmAndamento());
        assertEquals(largada[0], treino.getPosicoesX().get(jogador), DELTA);
        assertEquals(largada[1], treino.getPosicoesY().get(jogador), DELTA);
    }

    @Test
    void acelerarMoveOJogador() throws PecaQuebradaException {
        treino.iniciarCorrida();
        double x0 = treino.getPosicoesX().get(jogador);
        double y0 = treino.getPosicoesY().get(jogador);

        treino.aplicarComandoJogador(true, false, 0);
        for (int i = 0; i < 50; i++) {
            treino.atualizarFisica(0.1);
        }

        double deslocamento = Math.hypot(
                treino.getPosicoesX().get(jogador) - x0,
                treino.getPosicoesY().get(jogador) - y0);
        assertTrue(deslocamento > 0.0);
        assertTrue(treino.getTempoDecorrido() > 0.0);
    }

    // ---------- regras do treino ----------

    @Test
    void treinoPermiteLargarComPecaQuebrada() {
        motor.desgastar(1_000_000.0);
        assertTrue(motor.estaQuebrada());
        assertDoesNotThrow(() -> treino.iniciarCorrida());
        assertTrue(treino.isEmAndamento());
    }

    @Test
    void treinoNaoDesgastaAsPecas() throws PecaQuebradaException {
        double antes = motor.getDurabilidade();
        simularTreinoCompleto(40.0);
        treino.finalizarCorrida();
        assertEquals(antes, motor.getDurabilidade(), DELTA);
    }

    @Test
    void primeiroTempoNaPistaEhRecorde() throws PecaQuebradaException {
        simularTreinoCompleto(42.5);
        String resumo = treino.finalizarCorrida();

        assertNotNull(resumo);
        assertTrue(treino.isBateuRecorde());
        assertEquals(42.5, jogador.getRecordesPistas().get(NOME_PISTA), DELTA);
        assertFalse(treino.isEmAndamento());
    }

    @Test
    void tempoPiorNaoSubstituiORecorde() throws PecaQuebradaException {
        jogador.registrarRecorde(NOME_PISTA, 30.0);
        simularTreinoCompleto(40.0);
        treino.finalizarCorrida();

        assertFalse(treino.isBateuRecorde());
        assertEquals(30.0, jogador.getRecordesPistas().get(NOME_PISTA), DELTA);
    }

    @Test
    void tempoMelhorSubstituiORecorde() throws PecaQuebradaException {
        jogador.registrarRecorde(NOME_PISTA, 30.0);
        simularTreinoCompleto(25.0);
        treino.finalizarCorrida();

        assertTrue(treino.isBateuRecorde());
        assertEquals(25.0, jogador.getRecordesPistas().get(NOME_PISTA), DELTA);
    }

    @Test
    void ajudaDeCustoEhDadaMesmoSemRecorde() throws PecaQuebradaException {
        jogador.registrarRecorde(NOME_PISTA, 30.0);
        int moedasAntes = jogador.getMoedas();
        simularTreinoCompleto(40.0);
        treino.finalizarCorrida();

        assertEquals(moedasAntes + 25, jogador.getMoedas());
    }

    @Test
    void xpSemTempoValidoEhZero() {
        assertEquals(0, treino.calcularXpGanho(0.0));
    }

    @Test
    void xpSemRecordeEhOXpBase() {
        assertEquals(50, treino.calcularXpGanho(40.0));
    }

    @Test
    void xpComRecordeTemBonusDeCinquentaPorCento() throws PecaQuebradaException {
        simularTreinoCompleto(42.5);
        treino.finalizarCorrida();
        assertTrue(treino.isBateuRecorde());
        assertEquals(75, treino.calcularXpGanho(42.5));
    }
}
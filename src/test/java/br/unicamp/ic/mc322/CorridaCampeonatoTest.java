package br.unicamp.ic.mc322.race;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unicamp.ic.mc322.exception.PecaQuebradaException;
import br.unicamp.ic.mc322.race.CorridaCampeonato;
import br.unicamp.ic.mc322.race.DificuldadeBot;
import br.unicamp.ic.mc322.race.Pista;
import br.unicamp.ic.mc322.race.TipoTerreno;
import br.unicamp.ic.mc322.model.*;

/**
 * Testes da CorridaCampeonato. Dependem de Jogador, Veiculo, Bot e
 * DificuldadeBot, que sao de outros integrantes do grupo.
 *
 * @author Julio
 */
class CorridaCampeonatoTest {


    private Motor motor;
    private Jogador jogador;
    private Pista pista;

    @BeforeEach
    void preparar() {
        Carroceria carroceria = new Carroceria("Carroceria Teste", "Fusca", 100, 1, 800.0);
        motor = new Motor("Motor Teste", 80, 100, 1, 150.0);
        Roda roda = new Roda("Roda Teste", "Comum", 15, 100, 1);
        Suspensao suspensao = new Suspensao("Suspensao Teste", 1.0, 100, 1);
        Veiculo veiculo = new Veiculo(carroceria, motor, roda, suspensao);
        veiculo.calcularDesempenho();

        jogador = new Jogador("Teste", veiculo);
        pista = new Pista("Pista Teste", TipoTerreno.ASFALTO, 1000.0, 2);
    }

    private CorridaCampeonato criarCampeonato(int bots) {
        return new CorridaCampeonato(pista, jogador, bots, DificuldadeBot.MEDIO);
    }

    // ---------- quantidade de bots ----------

    @Test
    void tresBotsMaisOJogadorDaoQuatroPilotos() {
        assertEquals(4, criarCampeonato(3).getPilotos().size());
    }

    @Test
    void menosDeDoisBotsSobeParaDois() {
        assertEquals(3, criarCampeonato(0).getPilotos().size());
    }

    @Test
    void maisDeCincoBotsCaiParaCinco() {
        assertEquals(6, criarCampeonato(10).getPilotos().size());
    }

    // ---------- premiacao ----------

    @Test
    void premiosDoTopCinco() {
        CorridaCampeonato campeonato = criarCampeonato(5);
        assertEquals(50, campeonato.calcularRecompensaMoedas(1));
        assertEquals(30, campeonato.calcularRecompensaMoedas(2));
        assertEquals(20, campeonato.calcularRecompensaMoedas(3));
        assertEquals(10, campeonato.calcularRecompensaMoedas(4));
        assertEquals(5, campeonato.calcularRecompensaMoedas(5));
    }

    @Test
    void foraDoTopCincoNaoRecebePremio() {
        CorridaCampeonato campeonato = criarCampeonato(5);
        assertEquals(0, campeonato.calcularRecompensaMoedas(6));
        assertEquals(0, campeonato.calcularRecompensaMoedas(0));
    }

    // ---------- largada e peca quebrada ----------

    @Test
    void largadaComPecaQuebradaLancaExcecao() {
        motor.desgastar(1_000_000.0);
        CorridaCampeonato campeonato = criarCampeonato(2);

        PecaQuebradaException e = assertThrows(PecaQuebradaException.class,
                () -> campeonato.iniciarCorrida());
        assertNotNull(e.getMessage());
        assertFalse(campeonato.isEmAndamento());
    }

    @Test
    void largadaSemPecaQuebradaFuncionaEPosicionaTodos() {
        CorridaCampeonato campeonato = criarCampeonato(3);
        assertDoesNotThrow(() -> campeonato.iniciarCorrida());

        assertTrue(campeonato.isEmAndamento());
        for (Piloto p : campeonato.getPilotos()) {
            assertNotNull(campeonato.getPosicoesX().get(p));
            assertNotNull(campeonato.getPosicoesY().get(p));
            assertNotNull(campeonato.getAngulos().get(p));
        }
    }

    // ---------- fim da corrida ----------

    @Test
    void classificacaoFinalComecaVazia() {
        assertTrue(criarCampeonato(2).getClassificacaoFinal().isEmpty());
    }

    @Test
    void finalizarDesgastaPecasEPremiaOJogador() throws PecaQuebradaException {
        CorridaCampeonato campeonato = criarCampeonato(2);
        campeonato.iniciarCorrida();
        double durabilidadeAntes = motor.getDurabilidade();
        int moedasAntes = jogador.getMoedas();

        String resumo = campeonato.finalizarCorrida();

        assertNotNull(resumo);
        assertFalse(campeonato.isEmAndamento());
        assertEquals(campeonato.getPilotos().size(), campeonato.getClassificacaoFinal().size());
        assertTrue(motor.getDurabilidade() < durabilidadeAntes);
        // Todos ainda estao na largada (empate): o jogador, primeiro da lista, fica em 1o lugar.
        assertEquals(moedasAntes + 50, jogador.getMoedas());
    }
}
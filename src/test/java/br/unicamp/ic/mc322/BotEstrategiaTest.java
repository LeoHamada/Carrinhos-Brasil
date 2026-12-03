package br.unicamp.ic.mc322;

import br.unicamp.ic.mc322.model.*;
import br.unicamp.ic.mc322.race.*;
import br.unicamp.ic.mc322.strategy.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para {@link Bot}, {@link DificuldadeBot} e as implementações
 * do padrão Strategy ({@link BotAgressivo} e {@link BotCauteloso}).
 *
 * @author Luis Gustavo
 */
class BotEstrategiaTest {

    private Veiculo veiculo;
    private Motor motor;
    private Pista pistaAsfalto;
    private Pista pistaSinuosaFloresta;

    @BeforeEach
    void preparar() {
        Carroceria carroceria = new Carroceria("Carroceria Fusca", "Fusca", 100, 1, 800.0);
        motor = new Motor("Motor 1300", 60, 100, 1, 150.0);
        Roda roda = new Roda("Roda Urbana", "Urbano", 13, 100, 1);
        Suspensao susp = new Suspensao("Suspensão Original", 1.0, 100, 1);
        veiculo = new Veiculo(carroceria, motor, roda, susp);

        pistaAsfalto = new Pista("Circuito Asfalto", TipoTerreno.ASFALTO, 1000.0, 2);
        double[][] quadrado = {{0.0, 0.0}, {100.0, 0.0}, {100.0, 100.0}, {0.0, 100.0}};
        pistaSinuosaFloresta = new Pista("Trilha Sinuosa", TipoTerreno.FLORESTA, 1000.0, 2, quadrado);
    }

    @Test
    void dificuldadeBotPossuiTresNiveis() {
        assertEquals(3, DificuldadeBot.values().length);
        assertEquals(DificuldadeBot.FACIL, DificuldadeBot.valueOf("FACIL"));
        assertEquals(DificuldadeBot.MEDIO, DificuldadeBot.valueOf("MEDIO"));
        assertEquals(DificuldadeBot.DIFICIL, DificuldadeBot.valueOf("DIFICIL"));
    }

    @Test
    void construtorESettersDeBotValidamArgumentosNulos() {
        EstrategiaIA est = new BotAgressivo();

        assertThrows(IllegalArgumentException.class, () -> new Bot("Bot 1", veiculo, null, est));
        assertThrows(IllegalArgumentException.class, () -> new Bot("Bot 1", veiculo, DificuldadeBot.MEDIO, null));

        Bot bot = new Bot("Bot 1", veiculo, DificuldadeBot.FACIL, est);
        assertEquals(DificuldadeBot.FACIL, bot.getDificuldade());
        assertThrows(IllegalArgumentException.class, () -> bot.setEstrategia(null));
        assertThrows(IllegalArgumentException.class, () -> bot.decidirMovimento(null, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> bot.decidirMovimento(null, 0, 0, 0, 0));
    }

    @Test
    void botTrocaEstrategiaEmTempoDeExecucaoEAlteraComportamento() {
        Bot bot = new Bot("Bot Strategy", veiculo, DificuldadeBot.MEDIO, new BotAgressivo());
        double[] cmdAgressivo = bot.decidirMovimento(pistaAsfalto, 0.0, 0.0, 0.0, 1);

        bot.setEstrategia(new BotCauteloso());
        double[] cmdCauteloso = bot.decidirMovimento(pistaAsfalto, 0.0, 0.0, 0.0, 1);

        assertEquals(2, cmdAgressivo.length);
        assertEquals(2, cmdCauteloso.length);
        assertTrue(cmdAgressivo[0] > cmdCauteloso[0]);
    }

    @Test
    void botDecidirMovimentoRetornaComandosDentroDosLimites() {
        Bot bot = new Bot("Bot 2", veiculo, DificuldadeBot.DIFICIL, new BotAgressivo());
        double[] cmd = bot.decidirMovimento(pistaAsfalto, 0.0, 0.0, 0.0);

        assertTrue(cmd[0] >= 0.0 && cmd[0] <= 1.0);
        assertTrue(cmd[1] >= -1.0 && cmd[1] <= 1.0);

        // Índice fora do intervalo é normalizado com segurança via floorMod
        double[] cmdIndiceNegativo = bot.decidirMovimento(pistaAsfalto, 0.0, 0.0, 0.0, -1);
        assertTrue(cmdIndiceNegativo[0] >= 0.0 && cmdIndiceNegativo[0] <= 1.0);
        assertTrue(cmdIndiceNegativo[1] >= -1.0 && cmdIndiceNegativo[1] <= 1.0);
    }

    @Test
    void estrategiasRejeitamParametrosNulosEmCalcularAceleracao() {
        EstrategiaIA[] estrategias = {new BotAgressivo(), new BotCauteloso()};
        for (EstrategiaIA e : estrategias) {
            assertThrows(IllegalArgumentException.class,
                    () -> e.calcularAceleracao(null, pistaAsfalto, DificuldadeBot.MEDIO));
            assertThrows(IllegalArgumentException.class,
                    () -> e.calcularAceleracao(veiculo, null, DificuldadeBot.MEDIO));
            assertThrows(IllegalArgumentException.class,
                    () -> e.calcularAceleracao(veiculo, pistaAsfalto, null));
        }
    }

    @Test
    void botAgressivoEscalaPorDificuldadeEViraCorretamenteParaOAlvo() {
        BotAgressivo agressivo = new BotAgressivo();

        double acelFacil = agressivo.calcularAceleracao(veiculo, pistaSinuosaFloresta, DificuldadeBot.FACIL);
        double acelMedio = agressivo.calcularAceleracao(veiculo, pistaSinuosaFloresta, DificuldadeBot.MEDIO);
        double acelDificil = agressivo.calcularAceleracao(veiculo, pistaSinuosaFloresta, DificuldadeBot.DIFICIL);

        assertTrue(acelFacil < acelMedio && acelMedio < acelDificil);
        assertEquals(0.0, agressivo.calcularDirecao(0.0, 0.0, 10.0, 0.0, 0.0), 1e-6);
        assertEquals(0.0, agressivo.calcularDirecao(5.0, 5.0, 5.0, 5.0, 0.0), 1e-6);
        assertTrue(agressivo.calcularDirecao(0.0, 0.0, 0.0, 10.0, 0.0) > 0.0);
        assertTrue(agressivo.calcularDirecao(0.0, 0.0, 0.0, -10.0, 0.0) < 0.0);
    }

    @Test
    void botCautelosoReduzAceleracaoComPecaQuebradaEEstercaMaisSuave() {
        BotCauteloso cauteloso = new BotCauteloso();
        BotAgressivo agressivo = new BotAgressivo();

        double acelIntegro = cauteloso.calcularAceleracao(veiculo, pistaAsfalto, DificuldadeBot.DIFICIL);
        motor.desgastar(100.0);
        assertTrue(veiculo.temPecaQuebrada());
        double acelQuebrado = cauteloso.calcularAceleracao(veiculo, pistaAsfalto, DificuldadeBot.DIFICIL);

        assertTrue(acelQuebrado < acelIntegro);

        // Para um desvio pequeno (0,2 rad), o cauteloso esterça com menos ganho que o agressivo
        double dirCauteloso = cauteloso.calcularDirecao(0.0, 0.0, Math.cos(0.2), Math.sin(0.2), 0.0);
        double dirAgressivo = agressivo.calcularDirecao(0.0, 0.0, Math.cos(0.2), Math.sin(0.2), 0.0);
        assertTrue(dirCauteloso > 0.0 && dirCauteloso < dirAgressivo);
    }
}
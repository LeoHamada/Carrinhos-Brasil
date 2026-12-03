package br.unicamp.ic.mc322.race;

import br.unicamp.ic.mc322.exception.PecaQuebradaException;
import br.unicamp.ic.mc322.model.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para {@link Tracados}, {@link MascaraPista} e regras de
 * encerramento e balanceamento de bots em {@link Corrida}.
 *
 * @author Luis Gustavo
 */
class MascaraTracadoCorridaTest {

    private Jogador criarJogador() {
        Carroceria carroceria = new Carroceria("Carroceria Fusca", "Fusca", 100, 1, 800.0);
        Motor motor = new Motor("Motor 1300", 60, 100, 1, 150.0);
        Roda roda = new Roda("Roda Urbana", "Urbano", 13, 100, 1);
        Suspensao susp = new Suspensao("Suspensão Original", 1.0, 100, 1);
        return new Jogador("Piloto Teste", new Veiculo(carroceria, motor, roda, susp));
    }

    @Test
    void pistasComTracadosPersonalizadosRespeitamComprimentoDaVolta() {
        Pista unicamp = new Pista("Unicamp", TipoTerreno.URBANO, 3000.0, 4, Tracados.UNICAMP);
        Pista amazonia = new Pista("Amazônia", TipoTerreno.FLORESTA, 3600.0, 3, Tracados.AMAZONIA);

        assertEquals(Tracados.UNICAMP.length, unicamp.getWaypoints().size());
        assertEquals(Tracados.AMAZONIA.length, amazonia.getWaypoints().size());
        assertEquals(3000.0, perimetro(unicamp.getWaypoints()), 1e-6);
        assertEquals(3600.0, perimetro(amazonia.getWaypoints()), 1e-6);
    }

    @Test
    void pistaSemMascaraOuComImagemInexistentePermaneceInativaESegura() {
        Pista pista = new Pista("Sem Imagem", TipoTerreno.URBANO, 3000.0, 2, Tracados.UNICAMP);
        assertFalse(pista.temMascaraAtiva());
        assertTrue(pista.estaNaPista(99999.0, -99999.0));
        assertEquals(0, pista.getOverlayMascaraPng().length);

        pista.carregarMascara("/imagens/pistas/nao_existe.jpg");
        assertFalse(pista.temMascaraAtiva());
        assertTrue(pista.estaNaPista(99999.0, -99999.0));
    }

    @Test
    void mascaraDaUnicampAtivaComWaypointsNaPistaEBloqueiaAreaExterna() {
        Pista unicamp = new Pista("Unicamp", TipoTerreno.URBANO, 3000.0, 4, Tracados.UNICAMP);
        unicamp.carregarMascara("/imagens/pistas/pista_unicamp.jpg");

        assertTrue(unicamp.temMascaraAtiva());
        assertTrue(unicamp.getOverlayMascaraPng().length > 0);
        for (double[] wp : unicamp.getWaypoints()) {
            assertTrue(unicamp.estaNaPista(wp[0], wp[1]));
        }
        assertFalse(unicamp.estaNaPista(100000.0, 100000.0));
    }

    @Test
    void mascaraDaAmazoniaAtivaComWaypointsNaPistaEBloqueiaAreaExterna() {
        Pista amazonia = new Pista("Amazônia", TipoTerreno.FLORESTA, 3600.0, 3, Tracados.AMAZONIA);
        amazonia.carregarMascara("/imagens/pistas/pista_amazonia.jpg");

        assertTrue(amazonia.temMascaraAtiva());
        assertTrue(amazonia.getOverlayMascaraPng().length > 0);
        for (double[] wp : amazonia.getWaypoints()) {
            assertTrue(amazonia.estaNaPista(wp[0], wp[1]));
        }
        assertFalse(amazonia.estaNaPista(100000.0, 100000.0));
    }

    @Test
    void corridaEncerraQuandoUmBotCompletaTodasAsVoltasAntesDoJogador() throws PecaQuebradaException {
        Pista pista = new Pista("Circuito Rápido", TipoTerreno.ASFALTO, 2000.0, 1);
        Jogador jogador = criarJogador();
        CorridaCampeonato camp = new CorridaCampeonato(pista, jogador, 2, DificuldadeBot.MEDIO);
        camp.iniciarCorrida();

        Piloto botVencedor = camp.getPilotos().get(1);
        double[] largada = pista.getWaypoints().get(0);
        camp.posicoesX.put(botVencedor, largada[0]);
        camp.posicoesY.put(botVencedor, largada[1]);
        camp.proximoWaypoint.put(botVencedor, 0);

        camp.atualizarFisica(0.05);

        assertFalse(camp.isEmAndamento());
        assertEquals(1, camp.getVoltasCompletas().get(botVencedor));
        assertEquals(0, camp.getVoltasCompletas().get(jogador));

        camp.finalizarCorrida();
        assertSame(botVencedor, camp.getClassificacaoFinal().get(0));
    }

    @Test
    void velocidadeDosBotsCresceConformeDificuldade() throws PecaQuebradaException {
        double velFacil = simularVelocidadeBot1(DificuldadeBot.FACIL);
        double velMedio = simularVelocidadeBot1(DificuldadeBot.MEDIO);
        double velDificil = simularVelocidadeBot1(DificuldadeBot.DIFICIL);

        assertTrue(velFacil > 0.0);
        assertTrue(velFacil < velMedio);
        assertTrue(velMedio < velDificil);
    }

    private double simularVelocidadeBot1(DificuldadeBot dif) throws PecaQuebradaException {
        Pista pista = new Pista("Oval", TipoTerreno.ASFALTO, 4000.0, 2);
        CorridaCampeonato camp = new CorridaCampeonato(pista, criarJogador(), 2, dif);
        camp.iniciarCorrida();
        for (int i = 0; i < 40; i++) {
            camp.atualizarFisica(0.05);
        }
        Piloto bot1 = camp.getPilotos().get(1);
        return camp.getVelocidades().get(bot1);
    }

    private double perimetro(List<double[]> pontos) {
        double total = 0.0;
        for (int i = 0; i < pontos.size(); i++) {
            double[] a = pontos.get(i);
            double[] b = pontos.get((i + 1) % pontos.size());
            total += Math.hypot(b[0] - a[0], b[1] - a[1]);
        }
        return total;
    }
}
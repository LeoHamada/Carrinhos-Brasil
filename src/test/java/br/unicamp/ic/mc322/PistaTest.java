package br.unicamp.ic.mc322.race;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

import br.unicamp.ic.mc322.race.Pista;
import br.unicamp.ic.mc322.race.TipoTerreno;

/**
 * Testes da classe Pista.
 *
 * @author Julio
 */
class PistaTest {

    private static final double DELTA = 1e-9;

    private void conferirTerreno(TipoTerreno terreno, double desgaste, double velocidade, double aderencia) {
        Pista pista = new Pista("Pista Teste", terreno, 1000.0, 1);
        assertEquals(desgaste, pista.getFatorDesgaste(), DELTA);
        assertEquals(velocidade, pista.getModificadorVelocidade(), DELTA);
        assertEquals(aderencia, pista.getModificadorAderencia(), DELTA);
    }

    @Test
    void parametrosDoAsfalto() {
        conferirTerreno(TipoTerreno.ASFALTO, 1.2, 1.0, 1.0);
    }

    @Test
    void parametrosDaTerra() {
        conferirTerreno(TipoTerreno.TERRA, 1.67, 0.7, 0.7);
    }

    @Test
    void parametrosDoUrbano() {
        conferirTerreno(TipoTerreno.URBANO, 1.35, 0.94, 0.95);
    }

    @Test
    void parametrosDaSubida() {
        conferirTerreno(TipoTerreno.SUBIDA, 1.45, 0.75, 0.8);
    }

    @Test
    void parametrosDaFloresta() {
        conferirTerreno(TipoTerreno.FLORESTA, 1.8, 0.65, 0.65);
    }

    @Test
    void terrenosPioresReduzemVelocidadeEAumentamDesgaste() {
        TipoTerreno[] ordem = {
            TipoTerreno.ASFALTO, TipoTerreno.URBANO, TipoTerreno.SUBIDA,
            TipoTerreno.TERRA, TipoTerreno.FLORESTA
        };
        for (int i = 0; i < ordem.length - 1; i++) {
            Pista melhor = new Pista("A", ordem[i], 1000.0, 1);
            Pista pior = new Pista("B", ordem[i + 1], 1000.0, 1);
            assertTrue(melhor.getModificadorVelocidade() > pior.getModificadorVelocidade());
            assertTrue(melhor.getFatorDesgaste() < pior.getFatorDesgaste());
        }
    }

    @Test
    void getsDevolvemOsValoresDoConstrutor() {
        Pista pista = new Pista("Interlagos", TipoTerreno.ASFALTO, 4309.0, 5);
        assertEquals("Interlagos", pista.getNome());
        assertSame(TipoTerreno.ASFALTO, pista.getTipoTerreno());
        assertEquals(4309.0, pista.getComprimentoVolta(), DELTA);
        assertEquals(5, pista.getNumeroVoltas());
    }

    @Test
    void geraVinteEQuatroWaypoints() {
        Pista pista = new Pista("Teste", TipoTerreno.TERRA, 1000.0, 1);
        assertEquals(24, pista.getWaypoints().size());
    }

    @Test
    void primeiroWaypointFicaNoEixoX() {
        Pista pista = new Pista("Teste", TipoTerreno.TERRA, 1000.0, 1);
        double raio = 1000.0 / (2 * Math.PI);
        double[] primeiro = pista.getWaypoints().get(0);
        assertEquals(raio, primeiro[0], DELTA);
        assertEquals(0.0, primeiro[1], DELTA);
    }

    @Test
    void todosOsWaypointsFicamNoMesmoRaio() {
        Pista pista = new Pista("Teste", TipoTerreno.URBANO, 2000.0, 3);
        double raio = 2000.0 / (2 * Math.PI);
        List<double[]> pontos = pista.getWaypoints();
        for (double[] ponto : pontos) {
            assertEquals(2, ponto.length);
            assertEquals(raio, Math.hypot(ponto[0], ponto[1]), DELTA);
        }
    }
}
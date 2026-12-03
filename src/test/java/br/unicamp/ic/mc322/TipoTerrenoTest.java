package br.unicamp.ic.mc322;

import br.unicamp.ic.mc322.race.TipoTerreno;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Testes do enum TipoTerreno.
 *
 * @author Julio
 */
class TipoTerrenoTest {

    @Test
    void temOsCincoTerrenosDoProjeto() {
        assertEquals(5, TipoTerreno.values().length);
    }

    @Test
    void valueOfEncontraCadaTerreno() {
        assertEquals(TipoTerreno.ASFALTO, TipoTerreno.valueOf("ASFALTO"));
        assertEquals(TipoTerreno.TERRA, TipoTerreno.valueOf("TERRA"));
        assertEquals(TipoTerreno.URBANO, TipoTerreno.valueOf("URBANO"));
        assertEquals(TipoTerreno.SUBIDA, TipoTerreno.valueOf("SUBIDA"));
        assertEquals(TipoTerreno.FLORESTA, TipoTerreno.valueOf("FLORESTA"));
    }
}
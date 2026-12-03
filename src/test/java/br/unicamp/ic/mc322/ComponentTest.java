package br.unicamp.ic.mc322;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import br.unicamp.ic.mc322.model.*;

/**
 * Testes unitários para {@link Componente}, {@link Compravel} e {@link Reparavel}.
 *
 * @author Leonardo Hamada
 */
class ComponenteTest {

    /** Subclasse concreta auxiliar apenas para testar a classe abstrata Componente. */
    private static class ComponenteStub extends Componente {
        private static final long serialVersionUID = 1L;

        ComponenteStub(String nome, int custo, int nivelMinimo, double peso) {
            super(nome, custo, nivelMinimo, peso);
            configurarDesempenho(10.0, 20.0, 30.0, 40.0, 50.0);
        }

        @Override
        public void aplicarMelhoria() {
            aplicarMelhoriaBase();
        }
    }

    @Test
    void deveInicializarComponenteComValoresPadrao() {
        ComponenteStub c = new ComponenteStub("Peça Base", 1000, 2, 15.5);

        assertEquals("Peça Base", c.getNome());
        assertEquals(1000, c.getCusto());
        assertEquals(2, c.getNivelMinimo());
        assertEquals(15.5, c.getPeso(), 1e-6);
        assertEquals(0, c.getNivelMelhoria());
        assertEquals(100.0, c.getDurabilidade(), 1e-6);
        assertEquals(100.0, c.getDurabilidadeMaxima(), 1e-6);
        assertFalse(c.estaQuebrada());
        assertEquals(0, c.calcularCustoReparo());
    }

    @Test
    void deveLancarExcecaoParaParametrosInvalidosNoConstrutor() {
        assertThrows(IllegalArgumentException.class, () -> new ComponenteStub(null, 100, 1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new ComponenteStub("   ", 100, 1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new ComponenteStub("Peça", -1, 1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new ComponenteStub("Peça", 100, 0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new ComponenteStub("Peça", 100, 1, -0.1));
    }

    @Test
    void deveAplicarDesgasteSemFicarNegativoEMarcarComoQuebrada() {
        ComponenteStub c = new ComponenteStub("Peça", 1000, 1, 10.0);

        c.desgastar(35.0);
        assertEquals(65.0, c.getDurabilidade(), 1e-6);
        assertFalse(c.estaQuebrada());

        c.desgastar(100.0);
        assertEquals(0.0, c.getDurabilidade(), 1e-6);
        assertTrue(c.estaQuebrada());
    }

    @Test
    void deveLancarExcecaoParaDesgasteNegativo() {
        ComponenteStub c = new ComponenteStub("Peça", 1000, 1, 10.0);
        assertThrows(IllegalArgumentException.class, () -> c.desgastar(-5.0));
    }

    @Test
    void deveCalcularCustoDeReparoProporcionalEArredondarParaCima() {
        ComponenteStub c = new ComponenteStub("Peça", 101, 1, 10.0);
        c.desgastar(10.0); // 101 * 0.5 * 10 / 100 = 5.05 -> ceil = 6

        assertEquals(6, c.calcularCustoReparo());

        c.reparar();
        assertEquals(100.0, c.getDurabilidade(), 1e-6);
        assertEquals(0, c.calcularCustoReparo());
        assertFalse(c.estaQuebrada());
    }

    @Test
    void deveAumentarAtributosEmCincoPorCentoAoAplicarMelhoriaBase() {
        ComponenteStub c = new ComponenteStub("Peça", 1000, 1, 10.0);
        c.aplicarMelhoria();

        assertEquals(1, c.getNivelMelhoria());
        assertEquals(10.5, c.getVelocidadeMaxima(), 1e-6);
        assertEquals(21.0, c.getAceleracao(), 1e-6);
        assertEquals(31.5, c.getDirigibilidade(), 1e-6);
        assertEquals(42.0, c.getAderencia(), 1e-6);
        assertEquals(52.5, c.getEstabilidade(), 1e-6);
    }

    @Test
    void deveCumprirContratosDeCompravelEReparavel() {
        ComponenteStub c = new ComponenteStub("Peça", 500, 3, 5.0);
        Compravel compravel = c;
        Reparavel reparavel = c;

        assertEquals("Peça", compravel.getNome());
        assertEquals(500, compravel.getCusto());
        assertEquals(3, compravel.getNivelMinimo());

        c.desgastar(100.0);
        assertTrue(reparavel.estaQuebrada());
        assertEquals(250, reparavel.calcularCustoReparo());
        reparavel.reparar();
        assertEquals(100.0, reparavel.getDurabilidade(), 1e-6);
        assertFalse(reparavel.estaQuebrada());
    }
}
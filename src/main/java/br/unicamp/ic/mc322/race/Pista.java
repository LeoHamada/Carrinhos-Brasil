package br.unicamp.ic.mc322.race;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um circuito de corrida: o terreno, o tamanho da volta, o número
 * de voltas e os modificadores que o terreno aplica ao desempenho do veículo.
 * Também gera os waypoints (pontos de referência) que definem o traçado.
 *
 * @author Júlio
 * @version 1.0
 */
public class Pista {

    /** Quantidade de waypoints gerados para o traçado padrão. */
    private static final int QTD_WAYPOINTS = 24;

    private String nome;
    private TipoTerreno tipoTerreno;
    private double comprimentoVolta;
    private int numeroVoltas;
    private double fatorDesgaste;
    private double modificadorVelocidade;
    private double modificadorAderencia;
    private List<double[]> waypoints;

    /**
     * Cria uma pista e define, a partir do terreno, o desgaste e os
     * modificadores de velocidade e aderência. Gera também os waypoints.
     *
     * @param nome    nome da pista
     * @param terreno tipo de terreno da pista
     * @param comp    comprimento de uma volta
     * @param voltas  número de voltas da corrida
     */
    public Pista(String nome, TipoTerreno terreno, double comp, int voltas) {
        this.nome = nome;
        this.tipoTerreno = terreno;
        this.comprimentoVolta = comp;
        this.numeroVoltas = voltas;
        this.waypoints = new ArrayList<>();

        definirParametrosDoTerreno();
        gerarWaypoints();
    }

    /**
     * Define o fator de desgaste e os modificadores de velocidade e aderência
     * de acordo com o tipo de terreno.
     */
    private void definirParametrosDoTerreno() {
        switch (tipoTerreno) {
            case ASFALTO:
                this.fatorDesgaste = 1.2;
                this.modificadorVelocidade = 1.0;
                this.modificadorAderencia = 1.0;
                break;
            case TERRA:
                this.fatorDesgaste = 1.67;
                this.modificadorVelocidade = 0.7;
                this.modificadorAderencia = 0.7;
                break;
            case URBANO:
                this.fatorDesgaste = 1.35;
                this.modificadorVelocidade = 0.94;
                this.modificadorAderencia = 0.95;
                break;
            case SUBIDA:
                this.fatorDesgaste = 1.45;
                this.modificadorVelocidade = 0.75;
                this.modificadorAderencia = 0.8;
                break;
            case FLORESTA:
                this.fatorDesgaste = 1.8;
                this.modificadorVelocidade = 0.65;
                this.modificadorAderencia = 0.65;
                break;
        }
    }

    /**
     * Gera um traçado circular: distribui {@link #QTD_WAYPOINTS} pontos
     * igualmente espaçados ao redor de um círculo cujo perímetro é igual ao
     * comprimento da volta. Cada waypoint é um vetor {x, y}.
     */
    private void gerarWaypoints() {
        double raio = comprimentoVolta / (2 * Math.PI);
        for (int i = 0; i < QTD_WAYPOINTS; i++) {
            double angulo = 2 * Math.PI * i / QTD_WAYPOINTS;
            double x = raio * Math.cos(angulo);
            double y = raio * Math.sin(angulo);
            waypoints.add(new double[] {x, y});
        }
    }

    /** @return o nome da pista */
    public String getNome() {
        return nome;
    }

    /** @return o tipo de terreno da pista */
    public TipoTerreno getTipoTerreno() {
        return tipoTerreno;
    }

    /**
     * Acréscimo ao UML: a Corrida precisa do tamanho da volta para calcular o progresso.
     *
     * @return o comprimento de uma volta
     */
    public double getComprimentoVolta() {
        return comprimentoVolta;
    }

    /** @return o número de voltas da corrida */
    public int getNumeroVoltas() {
        return numeroVoltas;
    }

    /** @return o multiplicador de desgaste das peças neste terreno */
    public double getFatorDesgaste() {
        return fatorDesgaste;
    }

    /** @return o multiplicador aplicado a velocidade máxima do veículo */
    public double getModificadorVelocidade() {
        return modificadorVelocidade;
    }

    /** @return o multiplicador aplicado a aderência do veículo */
    public double getModificadorAderencia() {
        return modificadorAderencia;
    }

    /** @return a lista de waypoints do traçado */
    public List<double[]> getWaypoints() {
        return waypoints;
    }
}
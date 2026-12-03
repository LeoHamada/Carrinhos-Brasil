package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Veiculo;
import br.unicamp.ic.mc322.race.Bot;
import br.unicamp.ic.mc322.race.DificuldadeBot;
import br.unicamp.ic.mc322.race.Pista;

/**
 * Padrão Strategy: define COMO um bot pilota. O {@link br.unicamp.ic.mc322.race.Bot} delega para uma
 * implementação desta interface, então trocar o estilo de pilotagem é só trocar
 * o objeto (ver {@link br.unicamp.ic.mc322.race.Bot#setEstrategia(EstrategiaIA)}), sem if/else na corrida.
 *
 * Convenções (precisam ser as mesmas da física da Corrida):
 *  - ângulos em radianos, medidos como em Math.atan2 no sistema de coordenadas da pista;
 *  - direção positiva = esterçar no sentido em que o ângulo AUMENTA.
 *
 * As implementações não guardam estado entre chamadas: calcularAceleracao deriva
 * a curvatura da própria pista (waypoints) e calcularDirecao depende só dos argumentos.
 */
public interface EstrategiaIA {

    /**
     * Intensidade do acelerador neste instante.
     *
     * @param v veículo do bot
     * @param p pista atual (terreno, modificadores de aderência/velocidade)
     * @param d dificuldade escolhida na seleção de mapa
     * @return valor em [0.0, 1.0]: 0 = solta o acelerador, 1 = acelerador no fundo
     */
    double calcularAceleracao(Veiculo v, Pista p, DificuldadeBot d);

    /**
     * Esterçamento necessário para ir da posição atual até o waypoint alvo.
     *
     * @param x   posição X atual do bot
     * @param y   posição Y atual do bot
     * @param ax  posição X do waypoint alvo
     * @param ay  posição Y do waypoint alvo
     * @param ang ângulo atual do bot (radianos)
     * @return valor em [-1.0, 1.0]: -1 = esterço máximo no sentido negativo,
     *         0 = reto, 1 = esterço máximo no sentido positivo
     */
    double calcularDirecao(double x, double y, double ax, double ay, double ang);
}

package br.unicamp.ic.mc322.race;

import java.util.*;
import br.unicamp.ic.mc322.model.Piloto;
import br.unicamp.ic.mc322.model.Veiculo;
import br.unicamp.ic.mc322.strategy.EstrategiaIA;

/**
 * Piloto controlado pelo computador. Segue os waypoints da pista em loop e delega
 * a decisão de aceleração e esterço para a {@link EstrategiaIA} configurada
 * (padrão Strategy).
 *
 * @author Felipe Araújo
 */
public class Bot extends Piloto {

    private final DificuldadeBot dificuldade;
    private transient EstrategiaIA estrategia;
    private int waypointAtual;

    /**
     * Cria um novo piloto controlado por inteligência artificial.
     *
     * @param nome    Nome do bot (validado por {@link Piloto}).
     * @param veiculo Veículo do bot (validado por {@link Piloto}).
     * @param dif     Nível de dificuldade do bot.
     * @param est     Estratégia de pilotagem; pode ser qualquer implementação de {@link EstrategiaIA}.
     * @throws IllegalArgumentException Se algum argumento for nulo ou inválido.
     */
    public Bot(String nome, Veiculo veiculo, DificuldadeBot dif, EstrategiaIA est) {
        super(nome, veiculo);
        if (dif == null) {
            throw new IllegalArgumentException("A dificuldade do bot não pode ser nula.");
        }
        if (est == null) {
            throw new IllegalArgumentException("A estratégia do bot não pode ser nula.");
        }
        this.dificuldade = dif;
        this.estrategia = est;
        this.waypointAtual = 0;
    }

    /**
     * Calcula os comandos de movimentação do bot a cada passo da física da corrida.
     *
     * @param pista Pista atual da corrida.
     * @param x     Posição X atual do bot.
     * @param y     Posição Y atual do bot.
     * @param ang   Ângulo atual do bot em radianos.
     * @return Vetor {@code {aceleracao, direcao}}, onde {@code aceleracao} está em {@code [0, 1]}
     *         e {@code direcao} está em {@code [-1, 1]} (convenções detalhadas em {@link EstrategiaIA}).
     * @throws IllegalArgumentException Se a pista for nula.
     */
    public double[] decidirMovimento(Pista pista, double x, double y, double ang) {
        if (pista == null) {
            throw new IllegalArgumentException("A pista não pode ser nula.");
        }

        // Distância (em unidades da pista) a partir da qual o waypoint conta como alcançado.
        final double raioCapturaWaypoint = 40.0;

        List<double[]> waypoints = pista.getWaypoints();
        if (waypoints == null || waypoints.isEmpty()) {
            return new double[] {0.0, 0.0};
        }

        waypointAtual %= waypoints.size();
        double[] alvo = waypoints.get(waypointAtual);

        if (Math.hypot(alvo[0] - x, alvo[1] - y) <= raioCapturaWaypoint) {
            waypointAtual = (waypointAtual + 1) % waypoints.size(); // volta ao início a cada volta
            alvo = waypoints.get(waypointAtual);
        }

        double direcao = estrategia.calcularDirecao(x, y, alvo[0], alvo[1], ang);
        double aceleracao = estrategia.calcularAceleracao(getVeiculoAtivo(), pista, dificuldade);

        return new double[] {aceleracao, direcao};
    }

    /**
     * Troca o estilo de pilotagem do bot em tempo de execução.
     *
     * @param estrategia Nova estratégia de inteligência artificial a ser utilizada.
     * @throws IllegalArgumentException Se a estratégia for nula.
     */
    public void setEstrategia(EstrategiaIA estrategia) {
        if (estrategia == null) {
            throw new IllegalArgumentException("A estratégia do bot não pode ser nula.");
        }
        this.estrategia = estrategia;
    }

    /**
     * Retorna o nível de dificuldade configurado para o bot.
     *
     * @return Dificuldade do bot.
     */
    public DificuldadeBot getDificuldade() {
        return dificuldade;
    }

    /**
  * Calcula os comandos de movimentação do bot mirando diretamente o waypoint
  * sincronizado pela corrida.
  *
  * @param pista      Pista atual da corrida.
  * @param x          Posição X atual do bot.
  * @param y          Posição Y atual do bot.
  * @param ang        Ângulo atual do bot em radianos.
  * @param indiceAlvo Índice do próximo waypoint alvo na lista da pista.
  * @return Vetor {@code {aceleracao, direcao}} calculado pela estratégia ativa.
  * @throws IllegalArgumentException Se a pista for nula.
  */
    public double[] decidirMovimento(Pista pista, double x, double y, double ang, int indiceAlvo) {
        if (pista == null) {
            throw new IllegalArgumentException("A pista não pode ser nula.");
        }
        List<double[]> waypoints = pista.getWaypoints();
        if (waypoints == null || waypoints.isEmpty()) {
            return new double[] {0.0, 0.0};
        }

        waypointAtual = Math.floorMod(indiceAlvo, waypoints.size());
        double[] alvo = waypoints.get(waypointAtual);

        double direcao = estrategia.calcularDirecao(x, y, alvo[0], alvo[1], ang);
        double aceleracao = estrategia.calcularAceleracao(getVeiculoAtivo(), pista, dificuldade);
        return new double[] {aceleracao, direcao};
    }
}
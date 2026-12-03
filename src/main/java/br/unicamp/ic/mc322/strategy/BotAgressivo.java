package br.unicamp.ic.mc322.strategy;

import java.util.*;

import br.unicamp.ic.mc322.model.Veiculo;
import br.unicamp.ic.mc322.race.DificuldadeBot;
import br.unicamp.ic.mc322.race.Pista;

/**
 * Estratégia de pilotagem agressiva para bots: acelera forte em pistas de curvas suaves
 * ({@code multiplicadorReta}), reduz pouco em pistas sinuosas, ignora peças danificadas
 * e esterça de forma mais brusca. Não guarda estado entre chamadas, calculando a
 * curvatura diretamente a partir dos waypoints da pista.
 *
 * @author Felipe Araújo
 */
public class BotAgressivo implements EstrategiaIA {

    private final double multiplicadorReta;

    /**
     * Cria uma estratégia agressiva com o multiplicador padrão para trechos retos.
     */
    public BotAgressivo() {
        this.multiplicadorReta = 1.15;
    }

    /**
     * Calcula o nível de aceleração considerando dificuldade, curvatura média da pista
     * e aderência do terreno.
     *
     * @param v Veículo controlado pelo bot.
     * @param p Pista em que o bot está correndo.
     * @param d Dificuldade configurada para o bot.
     * @return Valor de aceleração no intervalo {@code [0.30, 1.0]}.
     * @throws IllegalArgumentException Se veículo, pista ou dificuldade forem nulos, ou se a dificuldade for desconhecida.
     */
    @Override
    public double calcularAceleracao(Veiculo v, Pista p, DificuldadeBot d) {
        if (v == null || p == null || d == null) {
            throw new IllegalArgumentException("Veículo, pista e dificuldade não podem ser nulos.");
        }

        final double limiarCurva = 0.15;        // fração de π (~27°) a partir da qual é "curva"
        final double penalidadeCurva = 0.35;
        final double penalidadeAderencia = 0.20;
        final double aceleracaoMinima = 0.30;   // nunca para de vez

        double aceleracao;
        switch (d) {
            case FACIL:   aceleracao = 0.80; break;
            case MEDIO:   aceleracao = 0.90; break;
            case DIFICIL: aceleracao = 1.00; break;
            default: throw new IllegalArgumentException("Dificuldade desconhecida: " + d);
        }

        // Curvatura média da pista (fração de π, 0..1), olhando 3 waypoints consecutivos em loop.
        List<double[]> waypoints = p.getWaypoints();
        double somaCurvas = 0.0;
        int total = 0;
        if (waypoints != null && waypoints.size() >= 3) {
            for (int i = 0; i < waypoints.size(); i++) {
                double[] a = waypoints.get(i);
                double[] b = waypoints.get((i + 1) % waypoints.size());
                double[] c = waypoints.get((i + 2) % waypoints.size());
                double desvio = Math.IEEEremainder(
                        Math.atan2(c[1] - b[1], c[0] - b[0]) - Math.atan2(b[1] - a[1], b[0] - a[0]),
                        2.0 * Math.PI);
                somaCurvas += Math.abs(desvio) / Math.PI;
                total++;
            }
        }
        double intensidadeCurva = (total == 0) ? 0.0 : somaCurvas / total;

        if (intensidadeCurva < limiarCurva) {
            aceleracao *= multiplicadorReta;                        // pista rápida: pé no fundo
        } else {
            aceleracao *= 1.0 - penalidadeCurva * intensidadeCurva; // pista curva: alivia pouco
        }

        double aderencia = Math.max(0.0, Math.min(1.0, p.getModificadorAderencia()));
        aceleracao *= 1.0 - penalidadeAderencia * (1.0 - aderencia);

        return Math.max(aceleracaoMinima, Math.min(1.0, aceleracao));
    }

    /**
     * Calcula o comando de direção com resposta rápida (ganho elevado) em direção ao waypoint alvo.
     *
     * @param x   Posição X atual do bot.
     * @param y   Posição Y atual do bot.
     * @param ax  Posição X do alvo (waypoint).
     * @param ay  Posição Y do alvo (waypoint).
     * @param ang Ângulo atual do bot em radianos.
     * @return Comando de esterço no intervalo {@code [-1.0, 1.0]}.
     */
    @Override
    public double calcularDirecao(double x, double y, double ax, double ay, double ang) {
        final double ganhoDirecao = 1.6; // esterço máximo com ~36° de erro

        if (Math.hypot(ax - x, ay - y) < 1e-9) {
            return 0.0;
        }
        double erro = Math.IEEEremainder(Math.atan2(ay - y, ax - x) - ang, 2.0 * Math.PI); // [-π, π]
        return Math.max(-1.0, Math.min(1.0, erro * ganhoDirecao));
    }
}
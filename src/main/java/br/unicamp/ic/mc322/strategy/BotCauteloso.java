package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Veiculo;
import br.unicamp.ic.mc322.race.DificuldadeBot;
import br.unicamp.ic.mc322.race.Pista;

import java.util.*;

/**
 * Estratégia de pilotagem cautelosa para bots: reduz bastante a aceleração conforme
 * a curva mais fechada da pista ({@code margemSegurancaCurva}), respeita a aderência
 * do terreno, reduz velocidade com peças quebradas e realiza esterço suave.
 * Não guarda estado entre chamadas, calculando a curvatura a partir dos waypoints da pista.
 *
 * @author Felipe Araújo
 */
public class BotCauteloso implements EstrategiaIA {

    private final double margemSegurancaCurva;

    /**
     * Cria uma estratégia cautelosa com margem de segurança padrão para curvas fechadas.
     */
    public BotCauteloso() {
        this.margemSegurancaCurva = 0.30;
    }

    /**
     * Calcula o nível de aceleração considerando dificuldade, curva mais acentuada da pista,
     * aderência do terreno e integridade das peças do veículo.
     *
     * @param v Veículo controlado pelo bot.
     * @param p Pista em que o bot está correndo.
     * @param d Dificuldade configurada para o bot.
     * @return Valor de aceleração no intervalo {@code [0.20, 1.0]}.
     * @throws IllegalArgumentException Se veículo, pista ou dificuldade forem nulos, ou se a dificuldade for desconhecida.
     */
    @Override
    public double calcularAceleracao(Veiculo v, Pista p, DificuldadeBot d) {
        if (v == null || p == null || d == null) {
            throw new IllegalArgumentException("Veículo, pista e dificuldade não podem ser nulos.");
        }

        final double penalidadeAderencia = 0.60;
        final double fatorPecaQuebrada = 0.60;
        final double aceleracaoMinima = 0.20;   // nunca para de vez

        double aceleracao;
        switch (d) {
            case FACIL:   aceleracao = 0.65; break;
            case MEDIO:   aceleracao = 0.75; break;
            case DIFICIL: aceleracao = 0.85; break;
            default: throw new IllegalArgumentException("Dificuldade desconhecida: " + d);
        }

        // Curva mais fechada da pista (fração de π, 0..1), olhando 3 waypoints consecutivos em loop.
        List<double[]> waypoints = p.getWaypoints();
        double intensidadeCurva = 0.0;
        if (waypoints != null && waypoints.size() >= 3) {
            for (int i = 0; i < waypoints.size(); i++) {
                double[] a = waypoints.get(i);
                double[] b = waypoints.get((i + 1) % waypoints.size());
                double[] c = waypoints.get((i + 2) % waypoints.size());
                double desvio = Math.IEEEremainder(
                        Math.atan2(c[1] - b[1], c[0] - b[0]) - Math.atan2(b[1] - a[1], b[0] - a[0]),
                        2.0 * Math.PI);
                intensidadeCurva = Math.max(intensidadeCurva, Math.abs(desvio) / Math.PI);
            }
        }

        // Curva de 90° ou mais já conta como "curva fechada" (curvaFechada = 1).
        double curvaFechada = Math.max(0.0, Math.min(1.0, intensidadeCurva * 2.0));
        aceleracao *= 1.0 - 2.0 * margemSegurancaCurva * curvaFechada;

        double aderencia = Math.max(0.0, Math.min(1.0, p.getModificadorAderencia()));
        aceleracao *= 1.0 - penalidadeAderencia * (1.0 - aderencia);

        if (v.temPecaQuebrada()) {
            aceleracao *= fatorPecaQuebrada;
        }

        return Math.max(aceleracaoMinima, Math.min(1.0, aceleracao));
    }

    /**
     * Calcula o comando de direção com resposta suave em direção ao waypoint alvo.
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
        final double ganhoDirecao = 1.0; // esterço máximo com ~57° de erro

        if (Math.hypot(ax - x, ay - y) < 1e-9) {
            return 0.0;
        }
        double erro = Math.IEEEremainder(Math.atan2(ay - y, ax - x) - ang, 2.0 * Math.PI); // [-π, π]
        return Math.max(-1.0, Math.min(1.0, erro * ganhoDirecao));
    }
}
package br.unicamp.ic.mc322.race;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.unicamp.ic.mc322.exception.PecaQuebradaException;
import br.unicamp.ic.mc322.model.Jogador;
import br.unicamp.ic.mc322.model.Piloto;
import br.unicamp.ic.mc322.model.Veiculo;

/**
 * guarda a pista, os pilotos e o estado de cada um (posição, ângulo e velocidade), e simula o movimento a cada passo de
 * tempo. As subclasses definem as regras, a premiação e o fim da corrida.
 *
 * @author Julio
 */
public abstract class Corrida {

    private static final double ATRITO = 5.0;
    private static final double FATOR_GIRO = 0.1;

    protected Pista pista;
    protected List<Piloto> pilotos;
    protected boolean emAndamento;
    protected double tempoDecorrido;
    protected Map<Piloto, Double> posicoesX;
    protected Map<Piloto, Double> posicoesY;
    protected Map<Piloto, Double> angulos;

    // Acréscimos ao UML
    protected Jogador jogador;
    protected Map<Piloto, Double> velocidades;
    protected Map<Piloto, Integer> proximoWaypoint;
    protected Map<Piloto, Integer> voltasCompletas;
    protected boolean comandoAcelerar;
    protected boolean comandoFrear;
    protected int comandoDirecao;

    /**
     * @param pista   pista onde a corrida acontece
     * @param jogador jogador que participa da corrida
     */
    public Corrida(Pista pista, Jogador jogador) {
        this.pista = pista;
        this.jogador = jogador;
        this.pilotos = new ArrayList<>();
        this.pilotos.add(jogador);
        this.emAndamento = false;
        this.tempoDecorrido = 0;
        this.posicoesX = new HashMap<>();
        this.posicoesY = new HashMap<>();
        this.angulos = new HashMap<>();
        this.velocidades = new HashMap<>();
        this.proximoWaypoint = new HashMap<>();
        this.voltasCompletas = new HashMap<>();
    }

    /**
     * Coloca todos os pilotos na largada (primeiro waypoint, virados para o
     * segundo) e marca a corrida como em andamento.
     *
     * @throws PecaQuebradaException se uma subclasse recusar a largada por peça quebrada
     */
    public void iniciarCorrida() throws PecaQuebradaException {
        List<double[]> pontos = pista.getWaypoints();
        double[] largada = pontos.get(0);
        double[] proximo = pontos.get(1);
        double angulo = Math.atan2(proximo[1] - largada[1], proximo[0] - largada[0]);

        for (Piloto p : pilotos) {
            posicoesX.put(p, largada[0]);
            posicoesY.put(p, largada[1]);
            angulos.put(p, angulo);
            velocidades.put(p, 0.0);
            proximoWaypoint.put(p, 1);
            voltasCompletas.put(p, 0);
        }

        tempoDecorrido = 0;
        emAndamento = true;
    }

    /**
     * Avança a simulação em um passo de tempo.
     *
     * @param deltaTempo tempo do passo, em segundos
     */
    public void atualizarFisica(double deltaTempo) {
        if (!emAndamento) {
            return;
        }
        tempoDecorrido += deltaTempo;

        List<double[]> pontos = pista.getWaypoints();
        double raioChegada = pista.getComprimentoVolta() / pontos.size();

        for (Piloto p : pilotos) {
            Veiculo v = p.getVeiculoAtivo();
            double[] comando = obterComando(p);
            double acel = comando[0];
            double dir = comando[1];

            // 1. Velocidade (freio vale o dobro; sem comando, o atrito desacelera)
            double velMax = v.getVelocidadeMaximaTotal() * pista.getModificadorVelocidade();
            double vel = velocidades.get(p);
            if (acel > 0) {
                vel += acel * v.getAceleracaoTotal() * deltaTempo;
            } else if (acel < 0) {
                vel += acel * v.getAceleracaoTotal() * 2 * deltaTempo;
            } else {
                vel -= ATRITO * deltaTempo;
            }
            vel = Math.max(0, Math.min(vel, velMax));
            velocidades.put(p, vel);

            // 2. Ângulo (depende da dirigibilidade e da aderência no terreno)
            double aderencia = v.getAderenciaTotal() * pista.getModificadorAderencia();
            double ang = angulos.get(p)
                    + dir * v.getDirigibilidadeTotal() * aderencia * FATOR_GIRO * deltaTempo;
            angulos.put(p, ang);

            // 3. Posição
            double x = posicoesX.get(p) + Math.cos(ang) * vel * deltaTempo;
            double y = posicoesY.get(p) + Math.sin(ang) * vel * deltaTempo;
            posicoesX.put(p, x);
            posicoesY.put(p, y);

            // 4. Waypoints e voltas
            int alvo = proximoWaypoint.get(p);
            double[] ponto = pontos.get(alvo);
            if (Math.hypot(ponto[0] - x, ponto[1] - y) < raioChegada) {
                if (alvo == 0) {
                    voltasCompletas.put(p, voltasCompletas.get(p) + 1);
                }
                proximoWaypoint.put(p, (alvo + 1) % pontos.size());
            }
        }

        if (voltasCompletas.get(jogador) >= pista.getNumeroVoltas()) {
            emAndamento = false;
        }
    }

    /**
     * Guarda os comandos do teclado do jogador.
     *
     * @param acel  true se está acelerando
     * @param freio true se está freando
     * @param dir   -1 esquerda, 0 reto, 1 direita
     */
    public void aplicarComandoJogador(boolean acel, boolean freio, int dir) {
        this.comandoAcelerar = acel;
        this.comandoFrear = freio;
        this.comandoDirecao = dir;
    }

    /**
     * Decide o comando de um piloto. Aqui só o jogador é tratado;
     * subclasses sobrescrevem para os bots.
     *
     * @param p piloto
     * @return vetor {aceleração, direção}, ambos de -1 a 1
     */
    protected double[] obterComando(Piloto p) {
        if (p == jogador) {
            double acel = comandoAcelerar ? 1.0 : (comandoFrear ? -1.0 : 0.0);
            return new double[] {acel, comandoDirecao};
        }
        return new double[] {0.0, 0.0};
    }

    /**
     * Encerra a corrida e aplica as regras de cada modalidade.
     *
     * @return resumo do resultado, para a tela exibir
     */
    public abstract String finalizarCorrida();

    public Pista getPista() {
        return pista;
    }

    public List<Piloto> getPilotos() {
        return pilotos;
    }

    public double getTempoDecorrido() {
        return tempoDecorrido;
    }

    // Acrescentar ao UML.
    public boolean isEmAndamento() {
        return emAndamento;
    }

    public Map<Piloto, Double> getPosicoesX() {
        return posicoesX;
    }

    public Map<Piloto, Double> getPosicoesY() {
        return posicoesY;
    }

    public Map<Piloto, Double> getAngulos() {
        return angulos;
    }
}
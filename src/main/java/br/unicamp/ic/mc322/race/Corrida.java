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
    private static final double FATOR_GIRO = 0.006;
    private static final double ESCALA_VELOCIDADE = 90.0;

    // Largada em grade: distância entre filas e entre lados, em "raios de chegada"
    private static final double ESPACO_FILA = 0.7;
    private static final double ESPACO_LADO = 0.35;

    // Proteções dos bots, em "raios de chegada" e recuperação de parede
    private static final double LIMITE_FORA_DA_PISTA = 6.0;
    private static final double RAIO_PASSOU_DIRETO = 4.0;
    private static final double TEMPO_BOT_PRESO = 0.8;
    private static final double DESLOCAMENTO_MINIMO_BOT = 1.5;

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
    protected Map<Piloto, Double> tempoPreso;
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
        this.tempoPreso = new HashMap<>();
    }

    /**
     * Coloca os pilotos na largada em grade (duas colunas, uma fila atrás da
     * outra, virados para o segundo waypoint) e marca a corrida como em andamento.
     *
     * @throws PecaQuebradaException se uma subclasse recusar a largada por peça quebrada
     */
    public void iniciarCorrida() throws PecaQuebradaException {
        List<double[]> pontos = pista.getWaypoints();
        double[] largada = pontos.get(0);
        double[] proximo = pontos.get(1);
        double angulo = Math.atan2(proximo[1] - largada[1], proximo[0] - largada[0]);

        double raioChegada = pista.getComprimentoVolta() / pontos.size();
        double espacoFila = raioChegada * ESPACO_FILA;
        double espacoLado = raioChegada * ESPACO_LADO;
        double frenteX = Math.cos(angulo);
        double frenteY = Math.sin(angulo);

        for (int i = 0; i < pilotos.size(); i++) {
            Piloto p = pilotos.get(i);

            int fila = i / 2;
            double lado = 0.0; // piloto sozinho (treino) fica no centro
            if (pilotos.size() > 1) {
                if (i % 2 == 0) {
                    lado = 1.0;  // esquerda
                } else {
                    lado = -1.0; // direita
                }
            }

            // "esquerda" do carro = (-frenteY, frenteX); "atrás" = -frente
            double x = largada[0] - frenteX * fila * espacoFila - frenteY * lado * espacoLado;
            double y = largada[1] - frenteY * fila * espacoFila + frenteX * lado * espacoLado;

            if (!pista.estaNaPista(x, y)) {
                double xCentro = largada[0] - frenteX * fila * espacoFila;
                double yCentro = largada[1] - frenteY * fila * espacoFila;
                double xMeio = (x + xCentro) * 0.5;
                double yMeio = (y + yCentro) * 0.5;
                if (pista.estaNaPista(xMeio, yMeio)) {
                    x = xMeio;
                    y = yMeio;
                } else if (pista.estaNaPista(xCentro, yCentro)) {
                    x = xCentro;
                    y = yCentro;
                } else {
                    x = largada[0];
                    y = largada[1];
                }
            }

            posicoesX.put(p, x);
            posicoesY.put(p, y);
            angulos.put(p, angulo);
            velocidades.put(p, 0.0);
            proximoWaypoint.put(p, 1);
            voltasCompletas.put(p, 0);
            tempoPreso.put(p, 0.0);
        }

        tempoDecorrido = 0;
        emAndamento = true;
    }

    /** Garante um comando válido: sem NaN/infinito e entre -1 e 1. */
    private double limitar(double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, valor));
    }

    /** Reduz o teto de velocidade e aceleração dos bots conforme a dificuldade. */
    private double fatorVelocidadeBot(Piloto p) {
        if (!(p instanceof Bot)) {
            return 1.0;
        }
        DificuldadeBot dif = ((Bot) p).getDificuldade();
        if (dif == null) {
            return 0.72;
        }
        switch (dif) {
            case FACIL:
                return 0.55;
            case MEDIO:
                return 0.72;
            case DIFICIL:
                return 0.90;
            default:
                return 0.72;
        }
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
        int n = pontos.size();
        double raioChegada = pista.getComprimentoVolta() / n;

        for (Piloto p : pilotos) {
            if (voltasCompletas.get(p) >= pista.getNumeroVoltas()) {
                velocidades.put(p, 0.0);
                continue;
            }

            Veiculo v = p.getVeiculoAtivo();
            double[] comando = obterComando(p);
            if (comando == null || comando.length < 2) {
                comando = new double[] {0.0, 0.0};
            }
            double acel = limitar(comando[0]);
            double dir = limitar(comando[1]);

            // 1. Velocidade (freio vale o dobro; sem comando, o atrito desacelera)
            double fatorBot = fatorVelocidadeBot(p);
            double velMax = v.getVelocidadeMaximaTotal() * pista.getModificadorVelocidade() * fatorBot;
            double vel = velocidades.get(p);
            if (acel > 0) {
                vel += acel * v.getAceleracaoTotal() * fatorBot * deltaTempo;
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

            // 3. Posição (com contenção na área trafegável binarizada da pista)
            double xAnt = posicoesX.get(p);
            double yAnt = posicoesY.get(p);
            double x = xAnt + Math.cos(ang) * vel * ESCALA_VELOCIDADE * deltaTempo;
            double y = yAnt + Math.sin(ang) * vel * ESCALA_VELOCIDADE * deltaTempo;
            boolean bateuParede = false;

            if (!pista.estaNaPista(x, y)) {
                bateuParede = true;
                if (pista.estaNaPista(x, yAnt)) {
                    y = yAnt;
                    vel *= 0.7;
                } else if (pista.estaNaPista(xAnt, y)) {
                    x = xAnt;
                    vel *= 0.7;
                } else if (pista.estaNaPista(xAnt, yAnt)) {
                    x = xAnt;
                    y = yAnt;
                    vel *= 0.3;
                }
            }

            // Recuperação de bot preso na parede (só atua quando o bot encosta na borda)
            if (p != jogador) {
                int alvoAtual = proximoWaypoint.get(p);
                double[] pontoAlvo = pontos.get(alvoAtual);
                if (bateuParede) {
                    double angAlvo = Math.atan2(pontoAlvo[1] - y, pontoAlvo[0] - x);
                    double diff = Math.atan2(Math.sin(angAlvo - ang), Math.cos(angAlvo - ang));
                    ang += diff * 0.25;

                    double deslocamento = Math.hypot(x - xAnt, y - yAnt);
                    if (deslocamento < DESLOCAMENTO_MINIMO_BOT) {
                        double preso = tempoPreso.getOrDefault(p, 0.0) + deltaTempo;
                        if (preso >= TEMPO_BOT_PRESO) {
                            double[] anterior = pontos.get((alvoAtual - 1 + n) % n);
                            x = anterior[0];
                            y = anterior[1];
                            ang = Math.atan2(pontoAlvo[1] - anterior[1], pontoAlvo[0] - anterior[0]);
                            vel = 0.0;
                            preso = 0.0;
                        }
                        tempoPreso.put(p, preso);
                    } else {
                        tempoPreso.put(p, 0.0);
                    }
                } else {
                    tempoPreso.put(p, 0.0);
                }
            }

            // Valor inválido: descarta este passo e para o piloto, em vez de espalhar NaN
            if (!Double.isFinite(vel) || !Double.isFinite(ang)
                    || !Double.isFinite(x) || !Double.isFinite(y)) {
                velocidades.put(p, 0.0);
                continue;
            }
            velocidades.put(p, vel);
            angulos.put(p, ang);
            posicoesX.put(p, x);
            posicoesY.put(p, y);

            // 4. Waypoints e voltas
            int alvo = proximoWaypoint.get(p);
            double[] ponto = pontos.get(alvo);
            double dx = ponto[0] - x;
            double dy = ponto[1] - y;
            double distancia = Math.hypot(dx, dy);

            // Bot perdido (longe demais do alvo): volta para o waypoint anterior, parado
            if (p != jogador && distancia > LIMITE_FORA_DA_PISTA * raioChegada) {
                double[] anterior = pontos.get((alvo - 1 + n) % n);
                posicoesX.put(p, anterior[0]);
                posicoesY.put(p, anterior[1]);
                angulos.put(p, Math.atan2(ponto[1] - anterior[1], ponto[0] - anterior[0]));
                velocidades.put(p, 0.0);
                tempoPreso.put(p, 0.0);
                continue;
            }

            boolean chegou = distancia < raioChegada;
            // Passou direto: o waypoint ficou para trás do carro, mas ainda perto
            boolean passouDireto = distancia < RAIO_PASSOU_DIRETO * raioChegada
                    && (dx * Math.cos(ang) + dy * Math.sin(ang)) < 0;

            if (chegou || passouDireto) {
                proximoWaypoint.put(p, (alvo + 1) % n);
                if (alvo == 0) {
                    int novasVoltas = voltasCompletas.get(p) + 1;
                    voltasCompletas.put(p, novasVoltas);
                    if (novasVoltas >= pista.getNumeroVoltas()) {
                        velocidades.put(p, 0.0);
                        emAndamento = false;
                        break;
                    }
                }
            }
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

    /**
     * Retorna a pista em que a corrida está sendo disputada.
     *
     * @return pista da corrida
     */
    public Pista getPista() {
    return pista;
    }

    /**
     * Retorna a lista de pilotos participantes (jogador e bots).
     *
     * @return lista de pilotos da corrida
     */
    public List<Piloto> getPilotos() {
    return pilotos;
    }

    /**
     * Retorna o tempo total decorrido desde a largada, em segundos.
     *
     * @return tempo decorrido em segundos
     */
    public double getTempoDecorrido() {
    return tempoDecorrido;
    }

    /**
     * Indica se a simulação da corrida ainda está ativa.
     *
     * @return {@code true} se a corrida estiver em andamento; {@code false} caso contrário
     */
    public boolean isEmAndamento() {
    return emAndamento;
    }

    /**
     * Retorna o mapa de coordenadas X atuais de cada piloto.
     *
     * @return mapa associando cada piloto à sua posição X
     */
    public Map<Piloto, Double> getPosicoesX() {
    return posicoesX;
    }

    /**
     * Retorna o mapa de coordenadas Y atuais de cada piloto.
     *
     * @return mapa associando cada piloto à sua posição Y
     */
    public Map<Piloto, Double> getPosicoesY() {
    return posicoesY;
    }

    /**
     * Retorna o mapa de ângulos de orientação atuais (em radianos) de cada piloto.
     *
     * @return mapa associando cada piloto ao seu ângulo atual
     */
    public Map<Piloto, Double> getAngulos() {
    return angulos;
    }

    /**
     * Devolve o mapa de velocidades atuais de cada piloto.
     *
     * @return mapa associando cada piloto à sua velocidade atual
     */
    public Map<Piloto, Double> getVelocidades() {
        return velocidades;
    }

    /**
     * Devolve o mapa de voltas completas de cada piloto.
     *
     * @return mapa associando cada piloto ao número de voltas completas
     */
    public Map<Piloto, Integer> getVoltasCompletas() {
        return voltasCompletas;
    }
}
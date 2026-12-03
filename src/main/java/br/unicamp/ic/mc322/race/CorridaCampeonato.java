package br.unicamp.ic.mc322.race;

import java.util.ArrayList;
import java.util.List;

import br.unicamp.ic.mc322.exception.PecaQuebradaException;
import br.unicamp.ic.mc322.model.Carroceria;
import br.unicamp.ic.mc322.model.Jogador;
import br.unicamp.ic.mc322.model.Motor;
import br.unicamp.ic.mc322.model.Piloto;
import br.unicamp.ic.mc322.model.Roda;
import br.unicamp.ic.mc322.model.Suspensao;
import br.unicamp.ic.mc322.model.Veiculo;
import br.unicamp.ic.mc322.strategy.BotAgressivo;
import br.unicamp.ic.mc322.strategy.BotCauteloso;
import br.unicamp.ic.mc322.strategy.EstrategiaIA;

/**
 * Corrida contra bots. Recusa a largada se o jogador tem peça quebrada, desgasta as peças dele 
 * e premia com moedas e XP conforme a posição final.
 *
 * @author Julio
 */
public class CorridaCampeonato extends Corrida {

    private int quantidadeBots;
    private DificuldadeBot dificuldade;
    private List<Piloto> classificacaoFinal;
    private int[] tabelaPremiosMoedas;

    private static final String[] MODELOS = {"Fusca", "Gol", "Opala", "Brasília", "Gurgel", "Troller", "Uno"};
    private static final int[] POTENCIAS_CV = {60, 75, 140, 65, 55, 120, 70};
    private static final double[] PESOS = {800.0, 900.0, 1200.0, 850.0, 700.0, 1500.0, 850.0};
    /**
     * @param pista   pista da corrida
     * @param jogador jogador que participa
     * @param qtdBots quantidade de bots 
     * @param dif     dificuldade dos bots
     */
    public CorridaCampeonato(Pista pista, Jogador jogador, int qtdBots, DificuldadeBot dif) {
        super(pista, jogador);
        this.quantidadeBots = Math.max(2, Math.min(5, qtdBots));
        this.dificuldade = dif;
        this.classificacaoFinal = new ArrayList<>();
        this.tabelaPremiosMoedas = new int[] {50, 30, 20, 10, 5};

        for (int i = 0; i < quantidadeBots; i++) {
            EstrategiaIA estrategia;
            if (i % 2 == 0) {
                estrategia = new BotAgressivo();
            } else {
                estrategia = new BotCauteloso();
            }
            pilotos.add(new Bot("Bot " + (i + 1), criarVeiculoBot(i), dificuldade, estrategia));
        }
    }

    /**
     * Cria um veículo para um bot, com modelo, potência e peso diferentes
     * conforme o número dele. A dificuldade é aplicada pela estratégia do bot.
     *
     * @param indice número do bot 
     */
    private Veiculo criarVeiculoBot(int indice) {
        int k = indice % MODELOS.length;

        Carroceria carroceria = new Carroceria("Carroceria " + MODELOS[k], MODELOS[k], 100, 1, PESOS[k]);
        Motor motor = new Motor("Motor " + MODELOS[k], POTENCIAS_CV[k], 100, 1, 150.0);
        Roda roda = new Roda("Roda Bot", "Comum", 15, 100, 1);
        Suspensao suspensao = new Suspensao("Suspensao Bot", 1.0, 100, 1);

        Veiculo veiculo = new Veiculo(carroceria, motor, roda, suspensao);
        veiculo.calcularDesempenho();
        return veiculo;
    }

    /**
     * Recusa a largada se o veículo do jogador tem peça quebrada; senão
     * larga normalmente.
     *
     * @throws PecaQuebradaException se alguma peça do jogador está quebrada
     */
    @Override
    public void iniciarCorrida() throws PecaQuebradaException {
        if (jogador.getVeiculoAtivo().temPecaQuebrada()) {
            throw new PecaQuebradaException("Há peças quebradas: repare o veículo antes de correr");
        }
        super.iniciarCorrida();
    }

    /** Os bots decidem o movimento pela estratégia; o jogador usa o teclado. */
    @Override
    protected double[] obterComando(Piloto p) {
        if (p instanceof Bot) {
            Bot bot = (Bot) p;
                return bot.decidirMovimento(pista, posicoesX.get(p), posicoesY.get(p), angulos.get(p), proximoWaypoint.get(p));
        }
        return super.obterComando(p);
    }

    /**
     * Monta a classificação, desgasta as peças do jogador e dá moedas e XP conforme a posição.
     *
     * @return resumo do resultado para a tela exibir
     */
    @Override
    public String finalizarCorrida() {
        emAndamento = false;

        classificacaoFinal = new ArrayList<>(pilotos);
        classificacaoFinal.sort((a, b) -> Double.compare(progresso(b), progresso(a)));

        int posicao = classificacaoFinal.indexOf(jogador) + 1;
        int moedas = calcularRecompensaMoedas(posicao);
        int xp = Math.max(10, 60 - (posicao - 1) * 10);
        if (moedas > 0) {
            jogador.adicionarMoedas(moedas);
        }
        if (xp > 0) {
            jogador.adicionarXp(xp);
        }

        jogador.getVeiculoAtivo().aplicarDesgasteCorrida(pista.getFatorDesgaste());
        jogador.adicionarMoedas(moedas);
        jogador.adicionarXp(xp);

        return String.format("Você chegou em %dº lugar | +%d moedas | +%d XP", posicao, moedas, xp);
    }

    /**
     * Mede o quanto um piloto já avançou: waypoints percorridos, com desempate pela distância até o próximo waypoint.
     */
    private double progresso(Piloto p) {
        List<double[]> pontos = pista.getWaypoints();
        int n = pontos.size();
        int alvo = proximoWaypoint.get(p);
        int percorridos = voltasCompletas.get(p) * n + (alvo == 0 ? n : alvo);
        double[] ponto = pontos.get(alvo);
        double distancia = Math.hypot(ponto[0] - posicoesX.get(p), ponto[1] - posicoesY.get(p));
        return percorridos - distancia / pista.getComprimentoVolta();
    }

    /**
     * @param posicao posição final
     * @return moedas ganhas 
     */
    public int calcularRecompensaMoedas(int posicao) {
        if (posicao < 1 || posicao > tabelaPremiosMoedas.length) {
            return 0;
        }
        return tabelaPremiosMoedas[posicao - 1];
    }

    /** @return a classificação final (vazia até a corrida terminar) */
    public List<Piloto> getClassificacaoFinal() {
        return classificacaoFinal;
    }
}
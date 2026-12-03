package br.unicamp.ic.mc322.race;

import br.unicamp.ic.mc322.model.Jogador;

/**
 * Corrida contra o tempo. Não desgasta as peças, dá XP e uma ajuda de custo em moedas 
 * (evita o jogador ficar sem dinheiro para reparos) e registra o recorde da pista quando o jogador o supera.
 *
 * @author Julio
 */
public class CorridaTreino extends Corrida {

    private int ajudaCustoMoedas;
    private int xpBase;
    private boolean bateuRecorde;

    /**
     * @param pista   pista do treino
     * @param jogador jogador que vai treinar
     */
    public CorridaTreino(Pista pista, Jogador jogador) {
        super(pista, jogador);
        this.ajudaCustoMoedas = 25;
        this.xpBase = 50;
        this.bateuRecorde = false;
    }

    /**
     * Encerra o treino: confere o recorde, dá XP e a ajuda de custo.
     *
     * @return resumo do resultado para a tela exibir
     */
    @Override
    public String finalizarCorrida() {
        emAndamento = false;
        double tempoFinal = tempoDecorrido;

        Double melhorTempo = jogador.getRecordesPistas().get(pista.getNome());
        bateuRecorde = tempoFinal > 0 && (melhorTempo == null || tempoFinal < melhorTempo);
        if (bateuRecorde) {
            jogador.registrarRecorde(pista.getNome(), tempoFinal);
        }

        

        int xp = calcularXpGanho(tempoFinal);
        if (xp > 0) {
            jogador.adicionarXp(xp);
        }
        jogador.adicionarMoedas(ajudaCustoMoedas);
        jogador.adicionarMoedas(ajudaCustoMoedas);

        return String.format("Treino concluído em %.2f s%s | +%d XP | +%d moedas",
                tempoFinal, bateuRecorde ? " (NOVO RECORDE!)" : "", xp, ajudaCustoMoedas);
    }

    /**
     * XP base, com bônus de 50% se o recorde foi batido. 
     *
     * @param tempoFinal tempo total do treino, em segundos
     * @return XP ganho
     */
    public int calcularXpGanho(double tempoFinal) {
        if (tempoFinal <= 0) {
            return 0;
        }
        return bateuRecorde ? xpBase + xpBase / 2 : xpBase;
    }

    /** @return true se o último treino bateu o recorde da pista */
    public boolean isBateuRecorde() {
        return bateuRecorde;
    }
}
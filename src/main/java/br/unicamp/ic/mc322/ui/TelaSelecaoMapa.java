package br.unicamp.ic.mc322.ui;

import br.unicamp.ic.mc322.model.*;
import br.unicamp.ic.mc322.race.Corrida;
import br.unicamp.ic.mc322.race.CorridaCampeonato;
import br.unicamp.ic.mc322.race.CorridaTreino;
import br.unicamp.ic.mc322.race.DificuldadeBot;
import br.unicamp.ic.mc322.race.Pista;
import br.unicamp.ic.mc322.race.TipoTerreno;
import br.unicamp.ic.mc322.race.Tracados;
import java.util.*;

/**
 * Tela HTML de seleção de pista, quantidade de bots e nível de dificuldade
 * (opções de bots e dificuldade são exibidas apenas no modo campeonato).
 *
 * @author Felipe Araújo
 */
public class TelaSelecaoMapa {

    private final String modo;
    private int qtdBotsSelecionada = 3;
    private DificuldadeBot difSelecionada = DificuldadeBot.MEDIO;
    private final List<Pista> pistas = new ArrayList<>();
    private ControladorTelas ctrl;
    private String html = "";

    /**
     * Cria a tela de seleção de mapa para o modo de corrida informado e inicializa
     * as pistas disponíveis.
     *
     * @param modo Modo de corrida ({@link ControladorTelas#MODO_CAMPEONATO} ou
     *             {@link ControladorTelas#MODO_TREINO}).
     * @throws IllegalArgumentException Se o modo informado for inválido.
     */
    public TelaSelecaoMapa(String modo) {
        if (!ControladorTelas.MODO_CAMPEONATO.equals(modo) && !ControladorTelas.MODO_TREINO.equals(modo)) {
            throw new IllegalArgumentException("Modo de corrida inválido: " + modo);
        }
        this.modo = modo;
        pistas.add(new Pista("Campus Unicamp", TipoTerreno.ASFALTO, 4000, 3, Tracados.UNICAMP));
     pistas.add(new Pista("Circuito do Sertão", TipoTerreno.TERRA, 3500, 3, Tracados.SERTAO));
     pistas.add(new Pista("Bairro do Limoeiro", TipoTerreno.URBANO, 3000, 4, Tracados.LIMOEIRO));
     pistas.add(new Pista("Subida de Salvador", TipoTerreno.SUBIDA, 3200, 3, Tracados.SALVADOR));
     pistas.add(new Pista("Trilha da Amazônia", TipoTerreno.FLORESTA, 3600, 3, Tracados.AMAZONIA));
    }

    /**
     * Monta o HTML do formulário de seleção de pista e, no modo campeonato,
     * dos seletores de quantidade de bots e dificuldade.
     *
     * @param ctrl Controlador principal das telas.
     */
    public void exibir(ControladorTelas ctrl) {
        this.ctrl = ctrl;
        boolean campeonato = ControladorTelas.MODO_CAMPEONATO.equals(modo);
        StringBuilder corpo = new StringBuilder();
        corpo.append("<form action='/acao'><input type='hidden' name='a' value='largar'>")
                .append("<div class='caixa'><h2>Pista</h2><select name='pista'>");
        for (int i = 0; i < pistas.size(); i++) {
            Pista pista = pistas.get(i);
            corpo.append("<option value='").append(i).append("'>")
                    .append(ControladorTelas.escapar(pista.getNome())).append(" - ")
                    .append(pista.getTipoTerreno()).append(" - ")
                    .append(pista.getNumeroVoltas()).append(" voltas</option>");
        }
        corpo.append("</select></div>");
        if (campeonato) {
            corpo.append("<div class='caixa'><h2>Bots</h2><select name='bots'>");
            for (int n = 2; n <= 5; n++) {
                corpo.append("<option").append(n == qtdBotsSelecionada ? " selected" : "").append(">")
                        .append(n).append("</option>");
            }
            corpo.append("</select> <select name='dif'>");
            for (DificuldadeBot d : DificuldadeBot.values()) {
                corpo.append("<option").append(d == difSelecionada ? " selected" : "").append(">")
                        .append(d).append("</option>");
            }
            corpo.append("</select></div>");
        }
        corpo.append("<button>Largar</button><a class='b' href='/acao?a=menu'>Voltar</a></form>");
        html = ControladorTelas.pagina(campeonato ? "Campeonato" : "Treino", corpo.toString());
    }

    /**
     * Instancia a corrida correspondente às seleções enviadas pelo formulário.
     *
     * @param indicePista Índice textual da pista escolhida na lista de pistas.
     * @param bots        Quantidade textual de bots (utilizada no modo campeonato).
     * @param dif         Nome da constante de {@link DificuldadeBot} (utilizada no modo campeonato).
     * @return Instância de {@link CorridaTreino} ou {@link CorridaCampeonato} pronta para início.
     */
    Corrida montarCorrida(String indicePista, String bots, String dif) {
        Pista pista = pistas.get(Integer.parseInt(indicePista));
        Jogador jogador = ctrl.getJogadorAtivo();
        if (ControladorTelas.MODO_TREINO.equals(modo)) {
            return new CorridaTreino(pista, jogador);
        }
        qtdBotsSelecionada = Integer.parseInt(bots);
        difSelecionada = DificuldadeBot.valueOf(dif);
        return new CorridaCampeonato(pista, jogador, qtdBotsSelecionada, difSelecionada);
    }

    /**
     * Retorna o documento HTML gerado para a tela de seleção de mapa.
     *
     * @return Código HTML da tela.
     */
    @Override
    public String toString() {
        return html;
    }
}
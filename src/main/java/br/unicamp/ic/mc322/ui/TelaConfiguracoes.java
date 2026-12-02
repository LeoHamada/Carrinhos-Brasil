package br.unicamp.ic.mc322.ui;

import br.unicamp.ic.mc322.model.*;

/**
 * Tela HTML de configurações do jogo: ajusta volumes de música e efeitos,
 * alterna a exibição do velocímetro e remapeia as teclas de controle.
 *
 * @author Felipe Araújo
 */
public class TelaConfiguracoes {

    private ControladorTelas ctrl;
    private String html = "";

    /**
     * Cria uma nova instância da tela de configurações.
     */
    public TelaConfiguracoes() {
    }

    /**
     * Monta o HTML da tela de configurações refletindo os valores atuais de {@link Configuracao}.
     *
     * @param ctrl Controlador principal das telas.
     */
    public void exibir(ControladorTelas ctrl) {
        this.ctrl = ctrl;
        Configuracao c = ctrl.getConfiguracao();
        StringBuilder corpo = new StringBuilder();
        corpo.append("<form action='/acao' class='caixa'><input type='hidden' name='a' value='volume'>")
                .append("<p>Música <input type='range' name='musica' min='0' max='100' value='")
                .append(Math.round(c.getVolumeMusica() * 100)).append("'></p>")
                .append("<p>Efeitos <input type='range' name='efeitos' min='0' max='100' value='")
                .append(Math.round(c.getVolumeEfeitos() * 100)).append("'></p>")
                .append("<p><label><input type='checkbox' name='vel'")
                .append(c.isExibirVelocimetro() ? " checked" : "").append("> Exibir velocímetro</label></p>")
                .append("<button>Salvar</button></form>");
        corpo.append("<div class='caixa'><h2>Teclas</h2><p>Clique no campo e pressione a nova tecla.</p>");
        campoTecla(corpo, "ACELERAR", c.getTeclaAcelerar());
        campoTecla(corpo, "FREAR", c.getTeclaFrear());
        campoTecla(corpo, "ESQUERDA", c.getTeclaEsquerda());
        campoTecla(corpo, "DIREITA", c.getTeclaDireita());
        corpo.append("</div><a class='b' href='/acao?a=padrao'>Restaurar padrões</a>")
                .append("<a class='b' href='/acao?a=menu'>Voltar</a>");
        html = ControladorTelas.pagina("Configurações", corpo.toString());
    }

    private void campoTecla(StringBuilder corpo, String acao, String tecla) {
        corpo.append("<form action='/acao'><input type='hidden' name='a' value='tecla'>")
                .append("<input type='hidden' name='acao' value='").append(acao).append("'>")
                .append("<input type='hidden' name='tecla'>").append(acao).append(": ")
                .append("<input readonly value='").append(ControladorTelas.escapar(tecla))
                .append("' onkeydown=\"event.preventDefault();this.form.tecla.value=event.key.toUpperCase();")
                .append("this.form.submit();\"></form>");
    }

    /**
     * Grava a nova tecla associada à ação especificada ({@code ACELERAR}, {@code FREAR},
     * {@code ESQUERDA} ou {@code DIREITA}).
     *
     * @param acao      Nome da ação a ser remapeada.
     * @param novaTecla Identificador da nova tecla capturada.
     * @throws IllegalArgumentException Se nenhuma tecla válida for informada.
     */
    public void capturarNovaTecla(String acao, String novaTecla) {
        if (novaTecla == null || novaTecla.isEmpty()) {
            throw new IllegalArgumentException("Nenhuma tecla capturada.");
        }
        ctrl.getConfiguracao().alterarTecla(acao, novaTecla);
    }

    /**
     * Retorna o documento HTML gerado para a tela de configurações.
     *
     * @return Código HTML da tela.
     */
    @Override
    public String toString() {
        return html;
    }
}
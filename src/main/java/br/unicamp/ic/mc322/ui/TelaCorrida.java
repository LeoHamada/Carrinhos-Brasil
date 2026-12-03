package br.unicamp.ic.mc322.ui;

import br.unicamp.ic.mc322.model.*;
import br.unicamp.ic.mc322.race.Corrida;
import java.util.*;

/**
 * Tela HTML da corrida: renderiza o mapa visto de cima (top-down) em canvas,
 * captura os comandos de teclado no navegador e exibe o resultado final ao término.
 *
 * @author Felipe Araújo
 */
public class TelaCorrida {

    private boolean exibirVelocimetro;
    private ControladorTelas ctrl;
    private final StringBuilder corpo = new StringBuilder();
    private String html = "";

    /**
     * Cria uma nova instância da tela de corrida.
     */
    public TelaCorrida() {
    }

    /**
     * Monta o HTML da corrida em andamento com cronômetro, velocímetro opcional,
     * canvas da pista e script de leitura de teclado.
     *
     * @param ctrl Controlador principal das telas.
     */
    public void exibir(ControladorTelas ctrl) {
        this.ctrl = ctrl;
        Configuracao c = ctrl.getConfiguracao();
        Corrida corrida = ctrl.getCorridaAtual();
        exibirVelocimetro = c.isExibirVelocimetro();
        corpo.setLength(0);
        corpo.append("<p>Tempo: <b id='tempo'>0.00</b> s</p>");
        if (exibirVelocimetro) {
            corpo.append("<p>Velocidade máxima do veículo: ")
                    .append(String.format(Locale.ROOT, "%.1f",
                            ctrl.getJogadorAtivo().getVeiculoAtivo().getVelocidadeMaximaTotal()))
                    .append("</p>");
        }
        renderizarTopDown(corrida);
        processarTeclado();
        corpo.append("<a class='b' href='/acao?a=finalizar'>Encerrar corrida</a>");
        html = ControladorTelas.pagina("Corrida", corpo.toString());
    }

    /**
     * Gera o elemento {@code <canvas>} e o script responsáveis por desenhar o traçado
     * da pista visto de cima, conectando seus waypoints.
     *
     * @param corrida Corrida cuja pista será desenhada.
     */
    public void renderizarTopDown(Corrida corrida) {
        StringBuilder pontos = new StringBuilder("[");
        List<double[]> waypoints = corrida.getPista().getWaypoints();
        if (waypoints != null) {
            for (double[] w : waypoints) {
                if (pontos.length() > 1) {
                    pontos.append(',');
                }
                pontos.append(String.format(Locale.ROOT, "[%f,%f]", w[0], w[1]));
            }
        }
        pontos.append(']');
        corpo.append("<canvas id='mapa' width='900' height='520' style='background:#12151b;max-width:100%'></canvas>")
                .append("<script>(function(){var W=").append(pontos).append(";if(!W.length)return;")
                .append("var c=document.getElementById('mapa'),g=c.getContext('2d');")
                .append("var xs=W.map(function(a){return a[0]}),ys=W.map(function(a){return a[1]});")
                .append("var x0=Math.min.apply(null,xs),y0=Math.min.apply(null,ys);")
                .append("var s=Math.min((c.width-40)/((Math.max.apply(null,xs)-x0)||1),")
                .append("(c.height-40)/((Math.max.apply(null,ys)-y0)||1));")
                .append("g.strokeStyle='#e8a317';g.lineWidth=8;g.beginPath();")
                .append("W.forEach(function(a,i){var X=20+(a[0]-x0)*s,Y=20+(a[1]-y0)*s;")
                .append("if(i==0)g.moveTo(X,Y);else g.lineTo(X,Y);});g.closePath();g.stroke();})();</script>");
    }

    /**
     * Injeta o script que vincula o teclado do navegador às teclas configuradas
     * e envia periodicamente os comandos de direção e aceleração ao servidor (a cada 50 ms).
     */
    public void processarTeclado() {
        Configuracao c = ctrl.getConfiguracao();
        corpo.append("<script>(function(){")
                .append("function n(k){k=String(k).toUpperCase();")
                .append("return {UP:'ARROWUP',DOWN:'ARROWDOWN',LEFT:'ARROWLEFT',RIGHT:'ARROWRIGHT'}[k]||k;}")
                .append("var K={acel:n('").append(js(c.getTeclaAcelerar())).append("'),")
                .append("freio:n('").append(js(c.getTeclaFrear())).append("'),")
                .append("esq:n('").append(js(c.getTeclaEsquerda())).append("'),")
                .append("dir:n('").append(js(c.getTeclaDireita())).append("')};var p={};")
                .append("document.addEventListener('keydown',function(e){p[n(e.key)]=true;e.preventDefault();});")
                .append("document.addEventListener('keyup',function(e){p[n(e.key)]=false;});")
                .append("setInterval(function(){var d=(p[K.dir]?1:0)-(p[K.esq]?1:0);")
                .append("fetch('/tick?acel='+(p[K.acel]?1:0)+'&freio='+(p[K.freio]?1:0)+'&dir='+d)")
                .append(".then(function(r){return r.text();})")
                .append(".then(function(t){document.getElementById('tempo').textContent=t;});},50);")
                .append("})();</script>");
    }

    /**
     * Substitui o conteúdo da tela pela página de resumo do resultado final da corrida.
     *
     * @param resumo Texto descritivo com o resultado final da corrida.
     */
    public void exibirResultadoFinal(String resumo) {
        html = ControladorTelas.pagina("Resultado final",
                "<pre>" + ControladorTelas.escapar(resumo) + "</pre>"
                        + "<a class='b' href='/acao?a=menu'>Voltar ao menu</a>");
    }

    private static String js(String texto) {
        return texto == null ? "" : texto.replace("\\", "\\\\").replace("'", "\\'");
    }

    /**
     * Retorna o documento HTML gerado para a tela de corrida ou resultado final.
     *
     * @return Código HTML da tela.
     */
    @Override
    public String toString() {
        return html;
    }
}
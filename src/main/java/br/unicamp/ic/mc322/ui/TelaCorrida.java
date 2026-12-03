package br.unicamp.ic.mc322.ui;

import br.unicamp.ic.mc322.model.*;
import br.unicamp.ic.mc322.race.Corrida;
import br.unicamp.ic.mc322.race.MascaraPista;
import br.unicamp.ic.mc322.race.TipoTerreno;
import java.util.*;

/**
 * Tela HTML da corrida: renderiza o mapa visto de cima (top-down) em canvas
 * com os sprites dos veículos e pistas, destaque opcional da máscara binária
 * da área trafegável, captura os comandos de teclado no navegador e exibe o
 * resultado final ao término.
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
     * Monta o HTML da corrida em andamento com cronômetro, voltas, velocímetro opcional,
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

        corpo.append("<div class='caixa'>")
                .append("<b>Pista:</b> ").append(ControladorTelas.escapar(corrida.getPista().getNome()))
                .append(" | <b>Tempo:</b> <span id='tempo'>0.00</span> s")
                .append(" | <b>Volta:</b> <span id='volta'>0</span> / ")
                .append(corrida.getPista().getNumeroVoltas());
        if (exibirVelocimetro) {
            corpo.append(" | <b>Velocidade:</b> <span id='vel'>0.0</span> / ")
                    .append(String.format(Locale.ROOT, "%.1f",
                            ctrl.getJogadorAtivo().getVeiculoAtivo().getVelocidadeMaximaTotal()));
        }
        corpo.append("<br><small>Controles: Acelerar [").append(ControladorTelas.escapar(c.getTeclaAcelerar()))
                .append("] | Frear [").append(ControladorTelas.escapar(c.getTeclaFrear()))
                .append("] | Esquerda [").append(ControladorTelas.escapar(c.getTeclaEsquerda()))
                .append("] | Direita [").append(ControladorTelas.escapar(c.getTeclaDireita()))
                .append("]</small>");
        if (corrida.getPista().temMascaraAtiva()) {
            corpo.append(" &nbsp;|&nbsp; <label style='cursor:pointer'><input id='chk-mascara' type='checkbox'> Destacar pista e traçado</label>");
        }
        corpo.append("</div>");

        renderizarTopDown(corrida);
        processarTeclado();
        corpo.append("<style>")
                .append(".sp-sair-mini{display:inline-block;width:118px;height:54px;")
                .append("background-image:url('/ui/sprite_menu.png');background-size:660px 440px;")
                .append("background-repeat:no-repeat;background-position:-28px -4px;")
                .append("text-indent:-9999px;overflow:hidden;border:0;text-decoration:none;")
                .append("image-rendering:pixelated;transition:transform .08s}")
                .append(".sp-sair-mini:hover{background-position:-154px -4px;transform:scale(1.04)}")
                .append(".sp-sair-mini:active{transform:scale(0.98)}")
                .append("</style>")
                .append("<div style='margin-top:0.6rem'>")
                .append("<a class='sp-sair-mini' href='/acao?a=finalizar' title='Encerrar corrida'>Sair</a>")
                .append("</div>");
        html = ControladorTelas.pagina("Corrida", corpo.toString());
    }

    /**
     * Gera o elemento {@code <canvas>} e o script responsáveis por desenhar o fundo da pista,
     * o destaque da máscara binária, o traçado dos waypoints e os sprites rotacionados dos veículos.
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

        String imgPista = imagemDaPista(corrida.getPista().getTipoTerreno());
        boolean temMascara = corrida.getPista().temMascaraAtiva();
        MascaraPista m = corrida.getPista().getMascara();

        String projecaoJs;
        if (temMascara) {
            projecaoJs = String.format(Locale.ROOT,
                    "var minU=%.6f,maxU=%.6f,minV=%.6f,maxV=%.6f;"
                    + "var ox=minU*c.width,oy=minV*c.height;"
                    + "var rx=((maxU-minU)*c.width)/((x1-x0)||1),ry=((maxV-minV)*c.height)/((y1-y0)||1);"
                    + "function sx(x){return ox+(x-x0)*rx;}"
                    + "function sy(y){return oy+(y-y0)*ry;}",
                    m.getMinU(), m.getMaxU(), m.getMinV(), m.getMaxV());
        } else {
            projecaoJs = "var margem=48;"
                    + "var s=Math.min((c.width-2*margem)/((x1-x0)||1),(c.height-2*margem)/((y1-y0)||1));"
                    + "var ox=(c.width-(x1-x0)*s)/2,oy=(c.height-(y1-y0)*s)/2;"
                    + "function sx(x){return ox+(x-x0)*s;}"
                    + "function sy(y){return oy+(y-y0)*s;}";
        }

        corpo.append("<canvas id='mapa' width='1040' height='600' style='background:#12151b;max-width:100%;border-radius:8px;display:block'></canvas>")
                .append("<script>(function(){")
                .append("var W=").append(pontos).append(";")
                .append("var c=document.getElementById('mapa'),g=c.getContext('2d');")
                .append("var pistaImg=new Image();pistaImg.src='").append(imgPista).append("';")
                .append("var temMascara=").append(temMascara).append(";")
                .append("var maskImg=new Image();if(temMascara){maskImg.src='/mascara?t='+(Date.now());}")
                .append("var cacheSprites={};")
                .append("function obterSprite(src){")
                .append("if(!cacheSprites[src]){var im=new Image();im.src=src;cacheSprites[src]=im;}")
                .append("return cacheSprites[src];}")
                .append("var xs=W.map(function(a){return a[0]}),ys=W.map(function(a){return a[1]});")
                .append("var x0=Math.min.apply(null,xs),x1=Math.max.apply(null,xs);")
                .append("var y0=Math.min.apply(null,ys),y1=Math.max.apply(null,ys);")
                .append(projecaoJs)
                .append("window.atualizarCorrida=function(estado){")
                .append("g.clearRect(0,0,c.width,c.height);")
                .append("if(pistaImg.complete&&pistaImg.naturalWidth>0){g.drawImage(pistaImg,0,0,c.width,c.height);}")
                .append("else{g.fillStyle='#12151b';g.fillRect(0,0,c.width,c.height);}")
                .append("var chk=document.getElementById('chk-mascara');")
                .append("var mostrarGuia=chk&&chk.checked;")
                .append("if(temMascara&&mostrarGuia&&maskImg.complete&&maskImg.naturalWidth>0){")
                .append("g.drawImage(maskImg,0,0,c.width,c.height);}")
                .append("if(mostrarGuia&&W.length){")
                .append("g.save();g.strokeStyle='rgba(232,163,23,0.35)';g.lineWidth=4;g.setLineDash([10,8]);g.beginPath();")
                .append("W.forEach(function(a,i){var X=sx(a[0]),Y=sy(a[1]);if(i===0)g.moveTo(X,Y);else g.lineTo(X,Y);});")
                .append("g.closePath();g.stroke();g.restore();")
                .append("g.save();g.fillStyle='#ffffff';g.strokeStyle='#111';g.lineWidth=2;g.beginPath();")
                .append("g.arc(sx(W[0][0]),sy(W[0][1]),7,0,Math.PI*2);g.fill();g.stroke();g.restore();")
                .append("}")
                .append("if(!estado||!estado.carros)return;")
                .append("estado.carros.forEach(function(car){")
                .append("var cx=sx(car.x),cy=sy(car.y);")
                .append("g.save();g.translate(cx,cy);g.rotate(car.ang+Math.PI/2);")
                .append("g.imageSmoothingEnabled=false;")
                .append("var img=obterSprite(car.sprite);")
                .append("if(img.complete&&img.naturalWidth>0){g.drawImage(img,-6,-10,12,20);}")
                .append("else{g.fillStyle=car.jogador?'#ffd000':'#e63946';g.fillRect(-5,-9,10,18);}")
                .append("g.restore();")
                .append("g.save();g.font='bold 10px sans-serif';g.textAlign='center';")
                .append("g.fillStyle='rgba(0,0,0,0.7)';g.fillRect(cx-24,cy-23,48,12);")
                .append("g.fillStyle=car.jogador?'#ffd000':'#ffffff';g.fillText(car.nome,cx,cy-14);g.restore();")
                .append("});};")
                .append("pistaImg.onload=function(){window.atualizarCorrida(null);};")
                .append("maskImg.onload=function(){window.atualizarCorrida(null);};")
                .append("window.atualizarCorrida(null);")
                .append("})();</script>");
    }

    /**
     * Injeta o script que vincula o teclado do navegador às teclas configuradas,
     * envia periodicamente os comandos de direção e aceleração ao servidor (a cada 50 ms)
     * e redesenha os veículos no canvas a partir do estado recebido em JSON.
     */
    public void processarTeclado() {
        Configuracao c = ctrl.getConfiguracao();
        double volEfeitos = c.getVolumeEfeitos();
        double velMax = Math.max(0.1,
                ctrl.getJogadorAtivo().getVeiculoAtivo().getVelocidadeMaximaTotal());

        corpo.append("<audio id='sfx-motor' src='/audio/motor.mp3' loop preload='auto'></audio>")
                .append("<script>(function(){")
                .append("function n(k){k=String(k).toUpperCase();")
                .append("return {UP:'ARROWUP',DOWN:'ARROWDOWN',LEFT:'ARROWLEFT',RIGHT:'ARROWRIGHT'}[k]||k;}")
                .append("var K={acel:n('").append(js(c.getTeclaAcelerar())).append("'),")
                .append("freio:n('").append(js(c.getTeclaFrear())).append("'),")
                .append("esq:n('").append(js(c.getTeclaEsquerda())).append("'),")
                .append("dir:n('").append(js(c.getTeclaDireita())).append("')};")
                .append("var teclasJogo={};teclasJogo[K.acel]=true;teclasJogo[K.freio]=true;teclasJogo[K.esq]=true;teclasJogo[K.dir]=true;")
                .append("var motor=document.getElementById('sfx-motor');")
                .append(String.format(Locale.ROOT, "var VOL_SFX=%.3f,VEL_MAX=%.3f;", volEfeitos, velMax))
                .append("function tocarMotor(){if(!motor||VOL_SFX<=0)return;if(motor.paused){motor.volume=VOL_SFX*0.4;var pr=motor.play();if(pr&&pr.catch)pr.catch(function(){});}}")
                .append("document.addEventListener('click',tocarMotor,{once:true});")
                .append("var p={},ocupado=false;")
                .append("document.addEventListener('keydown',function(e){var t=n(e.key);if(teclasJogo[t]){p[t]=true;tocarMotor();e.preventDefault();}});")
                .append("document.addEventListener('keyup',function(e){var t=n(e.key);if(teclasJogo[t]){p[t]=false;}});")
                .append("tocarMotor();")
                .append("var timer=setInterval(function(){if(ocupado)return;ocupado=true;")
                .append("var d=(p[K.dir]?1:0)-(p[K.esq]?1:0);")
                .append("fetch('/tick?acel='+(p[K.acel]?1:0)+'&freio='+(p[K.freio]?1:0)+'&dir='+d)")
                .append(".then(function(r){return r.json();})")
                .append(".then(function(dados){")
                .append("document.getElementById('tempo').textContent=Number(dados.tempo).toFixed(2);")
                .append("var elVolta=document.getElementById('volta');if(elVolta)elVolta.textContent=dados.volta;")
                .append("var elVel=document.getElementById('vel');if(elVel)elVel.textContent=Number(dados.vel).toFixed(1);")
                .append("if(motor&&VOL_SFX>0){var r=Math.max(0,Math.min(1,Number(dados.vel)/VEL_MAX));")
                .append("motor.volume=Math.min(1,VOL_SFX*(0.35+0.65*(p[K.acel]?1:r)));")
                .append("motor.playbackRate=Math.max(0.6,Math.min(1.85,0.85+r*0.75+(p[K.acel]?0.15:0)));}")
                .append("if(window.atualizarCorrida)window.atualizarCorrida(dados);")
                .append("if(dados.emAndamento===false){if(motor)motor.pause();clearInterval(timer);window.location.href='/acao?a=finalizar';}")
                .append("ocupado=false;})")
                .append(".catch(function(){ocupado=false;});},50);")
                .append("})();</script>");
    }

    /**
     * Substitui o conteúdo da tela pela página de resumo do resultado final da corrida.
     *
     * @param resumo Texto descritivo com o resultado final da corrida.
     */
    public void exibirResultadoFinal(String resumo) {
        String cssSair = "<style>"
                + ".sp-sair-mini{display:inline-block;width:118px;height:54px;"
                + "background-image:url('/ui/sprite_menu.png');background-size:660px 440px;"
                + "background-repeat:no-repeat;background-position:-28px -4px;"
                + "text-indent:-9999px;overflow:hidden;border:0;text-decoration:none;"
                + "image-rendering:pixelated;transition:transform .08s}"
                + ".sp-sair-mini:hover{background-position:-154px -4px;transform:scale(1.04)}"
                + ".sp-sair-mini:active{transform:scale(0.98)}"
                + "</style>";

        html = ControladorTelas.pagina("Resultado final",
                cssSair
                        + "<div class='caixa'><pre style='margin:0;font-size:1.05rem'>"
                        + ControladorTelas.escapar(resumo) + "</pre></div>"
                        + "<div style='margin-top:0.6rem'>"
                        + "<a class='sp-sair-mini' href='/acao?a=menu' title='Voltar ao menu'>Sair</a>"
                        + "</div>");
    }

    static String imagemDaPista(TipoTerreno terreno) {
        if (terreno == null) {
            return "/imagens/pistas/pista_unicamp.jpg";
        }
        switch (terreno) {
            case FLORESTA:
                return "/imagens/pistas/pista_amazonia.jpg";
            case URBANO:
                return "/imagens/pistas/pista_unicamp.jpg";
            default:
                return "/imagens/pistas/pista_unicamp.jpg";
        }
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
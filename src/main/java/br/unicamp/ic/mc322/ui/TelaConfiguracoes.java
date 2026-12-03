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
     * Monta o HTML da tela de configurações refletindo os valores atuais de {@link Configuracao},
     * integrando os sprites de áudio.
     *
     * @param ctrl Controlador principal das telas.
     */
    public void exibir(ControladorTelas ctrl) {
        this.ctrl = ctrl;
        Configuracao c = ctrl.getConfiguracao();
        long volMusica = Math.round(c.getVolumeMusica() * 100);
        long volEfeitos = Math.round(c.getVolumeEfeitos() * 100);

        StringBuilder corpo = new StringBuilder();
        corpo.append("<style>")
                .append(".linha-vol{display:flex;flex-wrap:wrap;align-items:center;gap:.8rem;margin:.7rem 0}")
                .append(".linha-vol label{min-width:70px;font-weight:700}")
                .append(".sp-ico{display:inline-block;width:48px;height:48px;background-image:url('/ui/sprite_volume.png');")
                .append("background-size:420px 280px;background-repeat:no-repeat;cursor:pointer;image-rendering:pixelated}")
                .append(".sp-barra{display:inline-block;width:108px;height:22px;background-image:url('/ui/sprite_volume.png');")
                .append("background-size:420px 280px;background-repeat:no-repeat;image-rendering:pixelated}")
                .append(".linha-tecla{display:inline-block;margin:.3rem .6rem .3rem 0}")
                .append("</style>");

        corpo.append("<form action='/acao' class='caixa'><h2>Áudio e HUD</h2>")
                .append("<input type='hidden' name='a' value='volume'>")
                .append("<div class='linha-vol'><label>Música</label>")
                .append("<span id='ico-musica' class='sp-ico' title='Silenciar / Ativar música'></span>")
                .append("<span id='barra-musica' class='sp-barra'></span>")
                .append("<input id='rng-musica' type='range' name='musica' min='0' max='100' value='").append(volMusica).append("'>")
                .append("<b id='txt-musica'>").append(volMusica).append("%</b></div>")
                .append("<div class='linha-vol'><label>Efeitos</label>")
                .append("<span id='ico-efeitos' class='sp-ico' title='Silenciar / Ativar efeitos'></span>")
                .append("<span id='barra-efeitos' class='sp-barra'></span>")
                .append("<input id='rng-efeitos' type='range' name='efeitos' min='0' max='100' value='").append(volEfeitos).append("'>")
                .append("<b id='txt-efeitos'>").append(volEfeitos).append("%</b></div>")
                .append("<p><label><input type='checkbox' name='vel'")
                .append(c.isExibirVelocimetro() ? " checked" : "").append("> Exibir velocímetro</label></p>")
                .append("<button type='submit' class='sp-ui sp-salvar' title='Salvar'>Salvar</button></form>");

        corpo.append("<script>(function(){")
                .append("var ys=[120,145,170,196,221,246];")
                .append("function ligar(id,icoX,barX){")
                .append("var rng=document.getElementById('rng-'+id),ico=document.getElementById('ico-'+id),")
                .append("bar=document.getElementById('barra-'+id),txt=document.getElementById('txt-'+id);")
                .append("var ultimo=Math.max(20,Number(rng.value)||80);")
                .append("function atualizar(){var v=Number(rng.value);txt.textContent=v+'%';")
                .append("var nivel=v===0?0:Math.min(5,Math.ceil(v/20));")
                .append("ico.style.backgroundPosition=(-icoX)+'px '+(-(v===0?62:6))+'px';")
                .append("bar.style.backgroundPosition=(-barX)+'px '+(-ys[nivel])+'px';")
                .append("if(id==='musica'){var bgm=document.getElementById('bgm-jogo');if(bgm){bgm.volume=v/100;")
                .append("if(v>0&&bgm.paused){var pr=bgm.play();if(pr&&pr.catch)pr.catch(function(){});}else if(v===0){bgm.pause();}}}}")
                .append("rng.addEventListener('input',function(){if(Number(rng.value)>0)ultimo=Number(rng.value);atualizar();});")
                .append("ico.addEventListener('click',function(){rng.value=Number(rng.value)>0?0:ultimo;atualizar();});")
                .append("atualizar();}")
                .append("ligar('musica',79,50);ligar('efeitos',293,264);")
                .append("})();</script>");

        corpo.append("<div class='caixa'><h2>Teclas</h2><p>Clique no campo e pressione a nova tecla.</p>");
        campoTecla(corpo, "ACELERAR", c.getTeclaAcelerar());
        campoTecla(corpo, "FREAR", c.getTeclaFrear());
        campoTecla(corpo, "ESQUERDA", c.getTeclaEsquerda());
        campoTecla(corpo, "DIREITA", c.getTeclaDireita());
        corpo.append("</div><div class='acoes-linha'>")
              .append("<a class='sp-ui sp-padrao' href='/acao?a=padrao' title='Restaurar padrões'>Restaurar padrões</a>")
              .append("<a class='sp-ui sp-voltar' href='/acao?a=menu' title='Voltar'>Voltar</a></div>");
        html = ControladorTelas.pagina("Configurações", corpo.toString());
    }

    private void campoTecla(StringBuilder corpo, String acao, String tecla) {
        corpo.append("<form class='linha-tecla' action='/acao'><input type='hidden' name='a' value='tecla'>")
                .append("<input type='hidden' name='acao' value='").append(acao).append("'>")
                .append("<input type='hidden' name='tecla'><b>").append(acao).append(":</b> ")
                .append("<input readonly size='8' value='").append(ControladorTelas.escapar(tecla))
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
package br.unicamp.ic.mc322.ui;

import br.unicamp.ic.mc322.model.*;
import java.util.*;

/**
 * Tela HTML do menu principal: exibe informações do perfil ativo, atalhos para as
 * demais funcionalidades do jogo e a seção de seleção e criação de perfis.
 *
 * @author Felipe Araújo
 */
public class TelaMenuPrincipal {

    private ControladorTelas ctrl;
    private final StringBuilder corpo = new StringBuilder();
    private String html = "";

    /**
     * Cria uma nova instância da tela de menu principal.
     */
    public TelaMenuPrincipal() {
    }

    /**
     * Monta o HTML do menu principal com os dados do jogador ativo, links de navegação
     * com sprites e painel de gerenciamento de perfis.
     *
     * @param ctrl Controlador principal das telas.
     */
    public void exibir(ControladorTelas ctrl) {
        this.ctrl = ctrl;
        corpo.setLength(0);

        corpo.append("<style>")
                .append(".hud-perfil{display:flex;flex-wrap:wrap;justify-content:center;gap:1rem;align-items:center;font-size:1.05rem}")
                .append(".hud-badge{background:#12151c;border:2px solid #000;border-radius:999px;padding:.35rem .95rem;box-shadow:0 3px 0 #000}")
                .append(".menu-grid{display:flex;flex-direction:column;align-items:center;gap:.35rem;margin:1rem 0}")
                .append(".sp-menu{display:inline-block;width:250px;height:46px;background-image:url('/ui/sprite_menu.png');")
                .append("background-size:213% 800%;background-repeat:no-repeat;text-indent:-9999px;overflow:hidden;border:0;")
                .append("image-rendering:pixelated;transition:transform .08s,filter .12s}")
                .append(".sp-menu:hover{transform:scale(1.04);filter:hue-rotate(85deg) saturate(1.15)}")
                .append(".sp-camp{background-position:97.7% 18.1%}")
                .append(".sp-treino{background-position:97.7% 32.9%}")
                .append(".sp-garagem{background-position:97.7% 48.0%}")
                .append(".sp-autopecas{background-position:97.7% 63.1%}")
                .append(".sp-btn{display:inline-block;width:226px;height:56px;background-image:url('/ui/sprite_botoes.png');")
                .append("background-size:200% 500%;background-repeat:no-repeat;text-indent:-9999px;overflow:hidden;border:0;")
                .append("background-color:transparent;box-shadow:none;padding:0;margin:.2rem;cursor:pointer;")
                .append("image-rendering:pixelated;transition:transform .08s}")
                .append(".sp-btn:hover{transform:scale(1.04);background-color:transparent}")
                .append(".sp-criar{background-position:0% 0%}.sp-criar:hover{background-position:100% 0%}")
                .append(".sp-config{background-position:0% 75%}.sp-config:hover{background-position:100% 75%}")
                .append(".sp-sair{background-position:0% 100%}.sp-sair:hover{background-position:100% 100%}")
                .append(".form-perfil{display:flex;flex-wrap:wrap;align-items:center;gap:.6rem;margin-top:.8rem}")
                .append("</style>");

        Jogador j = ctrl.getJogadorAtivo();
        corpo.append("<div class='caixa hud-perfil'>");
        if (j == null) {
            corpo.append("<span>Nenhum perfil selecionado. Crie ou escolha um perfil abaixo para jogar.</span>");
        } else {
            corpo.append("<span class='hud-badge'>Perfil: <b>").append(ControladorTelas.escapar(j.getNome())).append("</b></span>")
                    .append("<span class='hud-badge'>Nível <b>").append(j.getNivel()).append("</b></span>")
                    .append("<span class='hud-badge'>XP <b>").append(j.getXp()).append("</b></span>")
                    .append("<span class='hud-badge'>Moedas: <b>").append(j.getMoedas()).append("</b></span>");
        }
        corpo.append("</div>");

        corpo.append("<div class='menu-grid'>")
                .append("<a class='sp-menu sp-camp' href='/acao?a=mapa&modo=CAMPEONATO' title='Campeonato'>Campeonato</a>")
                .append("<a class='sp-menu sp-treino' href='/acao?a=mapa&modo=TREINO' title='Treino'>Treino</a>")
                .append("<a class='sp-menu sp-garagem' href='/acao?a=garagem' title='Garagem'>Garagem</a>")
                .append("<a class='sp-menu sp-autopecas' href='/acao?a=autopecas' title='Auto-Peças'>Auto Peças</a>")
                .append("<a class='sp-btn sp-config' href='/acao?a=config' title='Configurações'>Configurações</a>")
                .append("<a class='sp-btn sp-sair' href='/acao?a=sair' title='Sair'>Sair</a>")
                .append("</div>");

        selecionarPerfil();
        html = ControladorTelas.pagina("Menu Principal", corpo.toString());
    }

    /**
     * Acrescenta ao corpo da página a seção de perfis, listando os perfis salvos em disco
     * e exibindo o formulário para criação de um novo perfil.
     */
    public void selecionarPerfil() {
        corpo.append("<div class='caixa'><h2>Perfis</h2><div>");
        try {
            List<String> perfis = ctrl.getGerenciadorSave().listarPerfisSalvos();
            for (String nome : perfis) {
                corpo.append("<a class='b' href='/acao?a=perfil&nome=")
                        .append(ControladorTelas.codificar(nome)).append("'>")
                        .append(ControladorTelas.escapar(nome)).append("</a>");
            }
            if (perfis.isEmpty()) {
                corpo.append("<p>Nenhum perfil salvo ainda.</p>");
            }
        } catch (Exception e) {
            corpo.append("<p>Não foi possível listar os perfis: ")
                    .append(ControladorTelas.escapar(e.getMessage())).append("</p>");
        }
        corpo.append("</div><form class='form-perfil' action='/acao'><input type='hidden' name='a' value='novoperfil'>")
                .append("<input name='nome' placeholder='Nome do novo perfil' required>")
                .append("<button type='submit' class='sp-btn sp-criar' title='Criar Perfil'>Criar</button></form></div>");
    }

    /**
     * Retorna o documento HTML gerado para a tela de menu principal.
     *
     * @return Código HTML da tela.
     */
    @Override
    public String toString() {
        return html;
    }
}
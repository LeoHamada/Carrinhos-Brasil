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
     * e painel de gerenciamento de perfis.
     *
     * @param ctrl Controlador principal das telas.
     */
    public void exibir(ControladorTelas ctrl) {
        this.ctrl = ctrl;
        corpo.setLength(0);
        Jogador j = ctrl.getJogadorAtivo();
        if (j == null) {
            corpo.append("<p>Nenhum perfil selecionado.</p>");
        } else {
            corpo.append("<p>Perfil: <b>").append(ControladorTelas.escapar(j.getNome())).append("</b> | Nível ")
                    .append(j.getNivel()).append(" | XP ").append(j.getXp())
                    .append(" | Moedas ").append(j.getMoedas()).append("</p>");
        }
        corpo.append("<div>")
                .append("<a class='b' href='/acao?a=mapa&modo=CAMPEONATO'>Campeonato</a>")
                .append("<a class='b' href='/acao?a=mapa&modo=TREINO'>Treino</a>")
                .append("<a class='b' href='/acao?a=garagem'>Garagem</a>")
                .append("<a class='b' href='/acao?a=autopecas'>Auto Peças</a>")
                .append("<a class='b' href='/acao?a=config'>Configurações</a>")
                .append("<a class='b' href='/acao?a=sair'>Sair</a></div>");
        selecionarPerfil();
        html = ControladorTelas.pagina("Menu Principal", corpo.toString());
    }

    /**
     * Acrescenta ao corpo da página a seção de perfis, listando os perfis salvos em disco
     * e exibindo o formulário para criação de um novo perfil.
     */
    public void selecionarPerfil() {
        corpo.append("<div class='caixa'><h2>Perfis</h2>");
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
        corpo.append("<form action='/acao'><input type='hidden' name='a' value='novoperfil'>")
                .append("<input name='nome' placeholder='Novo perfil' required>")
                .append("<button>Criar</button></form></div>");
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
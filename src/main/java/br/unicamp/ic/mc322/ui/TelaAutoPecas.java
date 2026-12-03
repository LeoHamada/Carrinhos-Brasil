package br.unicamp.ic.mc322.ui;

import br.unicamp.ic.mc322.model.*;
import java.util.*;

/**
 * Tela HTML da loja de auto peças: exibe o catálogo de componentes disponíveis
 * para compra e permite realizar melhorias nos itens do inventário do jogador.
 *
 * @author Felipe Araújo
 */
public class TelaAutoPecas {

    private ControladorTelas ctrl;
    private final StringBuilder corpo = new StringBuilder();
    private String html = "";

    /**
     * Cria uma nova instância da tela de auto peças.
     */
    public TelaAutoPecas() {
    }

    /**
     * Monta o HTML da tela de auto peças com moedas, nível, catálogo da loja
     * e opções de melhoria dos componentes do jogador ativo.
     *
     * @param ctrl Controlador principal das telas.
     */
    public void exibir(ControladorTelas ctrl) {
        this.ctrl = ctrl;
        corpo.setLength(0);
        Jogador j = ctrl.getJogadorAtivo();
        corpo.append("<p>Moedas: <b>").append(j.getMoedas()).append("</b> | Nível ")
                .append(j.getNivel()).append("</p>");
        atualizarCatalogo();
        List<Componente> inventario = j.getInventarioComponentes();
        corpo.append("<div class='caixa'><h2>Melhorar</h2><table>");
        for (int i = 0; i < inventario.size(); i++) {
            Componente c = inventario.get(i);
            corpo.append("<tr><td>").append(ControladorTelas.escapar(c.getNome())).append("</td><td>nível ")
                    .append(c.getNivelMelhoria()).append("</td><td>")
                    .append("<a class='b' href='/acao?a=melhorar&i=").append(i).append("'>Melhorar (")
                    .append(ctrl.getLoja().calcularCustoMelhoria(c)).append(" moedas)</a></td></tr>");
        }
        corpo.append("</table></div><a class='b' href='/acao?a=menu'>Voltar</a>");
        html = ControladorTelas.pagina("Auto Peças", corpo.toString());
    }

    /**
     * Acrescenta ao corpo da página a tabela com o catálogo atual de peças disponíveis na loja.
     */
    public void atualizarCatalogo() {
        List<Componente> catalogo = ctrl.getLoja().listarDisponiveis();
        corpo.append("<div class='caixa'><h2>Catálogo</h2><table><tr><th>Peça</th><th>Nível mínimo</th>")
                .append("<th>Preço</th><th></th></tr>");
        for (int i = 0; i < catalogo.size(); i++) {
            Componente c = catalogo.get(i);
            corpo.append("<tr><td>").append(ControladorTelas.escapar(c.getNome())).append("</td><td>")
                    .append(c.getNivelMinimo()).append("</td><td>").append(c.getCusto()).append("</td><td>")
                    .append("<a class='b' href='/acao?a=comprar&i=").append(i).append("'>Comprar</a></td></tr>");
        }
        corpo.append("</table></div>");
    }

    /**
     * Retorna o documento HTML gerado para a tela de auto peças.
     *
     * @return Código HTML da tela.
     */
    @Override
    public String toString() {
        return html;
    }
}
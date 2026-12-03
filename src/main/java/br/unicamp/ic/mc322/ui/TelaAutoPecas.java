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
        corpo.append("<div class='caixa'><b>Moedas:</b> <span class='custo-tag'>").append(j.getMoedas())
                .append("</span> &nbsp;|&nbsp; <b>Nível:</b> ").append(j.getNivel()).append("</div>");
        atualizarCatalogo();
        List<Componente> inventario = j.getInventarioComponentes();
        corpo.append("<div class='caixa'><h2>Melhorar</h2><table>")
                .append("<tr><th>Componente</th><th>Nível</th><th>Custo</th><th>Ação</th></tr>");
        for (int i = 0; i < inventario.size(); i++) {
            Componente c = inventario.get(i);
            corpo.append("<tr><td>").append(ControladorTelas.escapar(c.getNome())).append("</td><td>nível ")
                    .append(c.getNivelMelhoria()).append("</td>");
            try {
                int custoMelhoria = ctrl.getLoja().calcularCustoMelhoria(c);
                corpo.append("<td><span class='custo-tag'>").append(custoMelhoria).append(" moedas</span></td>")
                        .append("<td><a class='sp-ui sp-melhorar' href='/acao?a=melhorar&i=").append(i)
                        .append("' title='Melhorar'>Melhorar</a></td></tr>");
            } catch (IllegalStateException e) {
                corpo.append("<td>—</td><td><b>Nível máximo</b></td></tr>");
            }
        }
        corpo.append("</table></div><div class='acoes-linha'>")
                .append("<a class='sp-ui sp-voltar' href='/acao?a=menu' title='Voltar'>Voltar</a></div>");
        html = ControladorTelas.pagina("Auto Peças", corpo.toString());
    }

    /**
     * Acrescenta ao corpo da página a tabela com o catálogo atual de peças disponíveis na loja.
     */
    public void atualizarCatalogo() {
        List<Componente> catalogo = ctrl.getLoja().listarDisponiveis();
        List<Componente> inventario = ctrl.getJogadorAtivo().getInventarioComponentes();
        corpo.append("<div class='caixa'><h2>Catálogo</h2><table><tr><th>Peça</th><th>Nível mínimo</th>")
                .append("<th>Preço</th><th>Ação</th></tr>");
        for (int i = 0; i < catalogo.size(); i++) {
            Componente c = catalogo.get(i);
            boolean jaPossui = false;
            for (Componente item : inventario) {
                if (item.getClass().equals(c.getClass())
                        && item.getNome().equalsIgnoreCase(c.getNome())) {
                    jaPossui = true;
                    break;
                }
            }
            corpo.append("<tr><td>").append(ControladorTelas.escapar(c.getNome())).append("</td><td>")
                    .append(c.getNivelMinimo()).append("</td><td><span class='custo-tag'>")
                    .append(c.getCusto()).append(" moedas</span></td><td>");
            if (jaPossui) {
                corpo.append("<b>Já possui</b>");
            } else {
                corpo.append("<a class='sp-ui sp-comprar' href='/acao?a=comprar&i=").append(i)
                        .append("' title='Comprar'>Comprar</a>");
            }
            corpo.append("</td></tr>");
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
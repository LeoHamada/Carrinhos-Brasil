package br.unicamp.ic.mc322.ui;

import br.unicamp.ic.mc322.model.*;
import java.util.*;

/**
 * Tela HTML da garagem: apresenta os atributos totais do veículo ativo e o inventário
 * de componentes do jogador, permitindo equipar e reparar peças.
 *
 * @author Felipe Araújo
 */
public class TelaGaragem {

    private ControladorTelas ctrl;
    private final StringBuilder corpo = new StringBuilder();
    private String html = "";

    /**
     * Cria uma nova instância da tela de garagem.
     */
    public TelaGaragem() {
    }

    /**
     * Monta o HTML da garagem exibindo o status do veículo ativo e a lista de
     * componentes do inventário com ações de equipar e reparar.
     *
     * @param ctrl Controlador principal das telas.
     */
    public void exibir(ControladorTelas ctrl) {
        this.ctrl = ctrl;
        corpo.setLength(0);
        atualizarStatusVeiculo();
        Jogador j = ctrl.getJogadorAtivo();
        Veiculo v = j.getVeiculoAtivo();
        List<Componente> inventario = j.getInventarioComponentes();
        corpo.append("<div class='caixa'><h2>Inventário (Moedas: ").append(j.getMoedas())
                .append(")</h2><table><tr><th>Componente</th><th>Melhoria</th>")
                .append("<th>Durabilidade</th><th>Reparo</th><th>Ações</th></tr>");
        for (int i = 0; i < inventario.size(); i++) {
            Componente c = inventario.get(i);
            boolean equipado = (c == v.getCarroceria() || c == v.getMotor()
                    || c == v.getRoda() || c == v.getSuspensao());
            boolean precisaReparo = c.getDurabilidade() < c.getDurabilidadeMaxima();
            int custoReparo = c.calcularCustoReparo();

            corpo.append("<tr><td>").append(ControladorTelas.escapar(c.getNome()))
                    .append(equipado ? " <b>(Equipado)</b>" : "").append("</td><td>")
                    .append(c.getNivelMelhoria()).append("</td><td>")
                    .append(String.format(Locale.ROOT, "%.0f / %.0f", c.getDurabilidade(), c.getDurabilidadeMaxima()))
                    .append("</td><td>")
                    .append(precisaReparo ? "<span class='custo-tag'>" + custoReparo + " moedas</span>" : "—")
                    .append("</td><td>");

            if (!equipado) {
                corpo.append("<a class='b btn-equipar' href='/acao?a=equipar&i=").append(i).append("'>Equipar</a>");
            }
            if (precisaReparo) {
                corpo.append("<a class='b btn-reparar' href='/acao?a=reparar&i=").append(i).append("'>Reparar</a>");
            }
            if (equipado && !precisaReparo) {
                corpo.append("—");
            }
            corpo.append("</td></tr>");
        }
        corpo.append("</table></div><div class='acoes-linha'>")
              .append("<a class='sp-ui sp-voltar' href='/acao?a=menu' title='Voltar'>Voltar</a></div>");
        html = ControladorTelas.pagina("Garagem", corpo.toString());
    }

    /**
     * Acrescenta ao corpo da página o bloco com os atributos totais do veículo ativo
     * e alerta caso haja alguma peça quebrada.
     */
    public void atualizarStatusVeiculo() {
        Veiculo v = ctrl.getJogadorAtivo().getVeiculoAtivo();
        corpo.append("<div class='caixa'><h2>Veículo ativo</h2><table>")
                .append(linha("Velocidade máxima", v.getVelocidadeMaximaTotal()))
                .append(linha("Aceleração", v.getAceleracaoTotal()))
                .append(linha("Dirigibilidade", v.getDirigibilidadeTotal()))
                .append(linha("Aderência", v.getAderenciaTotal()))
                .append(linha("Estabilidade", v.getEstabilidadeTotal()))
                .append("</table>")
                .append(v.temPecaQuebrada() ? "<p>Há peça quebrada: repare antes de correr.</p>" : "")
                .append("</div>");
    }

    private String linha(String nome, double valor) {
        return "<tr><td>" + nome + "</td><td>" + String.format(Locale.ROOT, "%.1f", valor) + "</td></tr>";
    }

    /**
     * Retorna o documento HTML gerado para a tela de garagem.
     *
     * @return Código HTML da tela.
     */
    @Override
    public String toString() {
        return html;
    }
}
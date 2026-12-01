import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LojaAutoPecas implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Componente> catalogoComponentes;
    private Map<Integer, Integer> tabelaPrecosUpgrade;

    public LojaAutoPecas() {
        catalogoComponentes = new ArrayList<>();
        tabelaPrecosUpgrade = new HashMap<>();
        // Custo adicional por nível de melhoria.
        tabelaPrecosUpgrade.put(1, 100);
        tabelaPrecosUpgrade.put(2, 180);
        tabelaPrecosUpgrade.put(3, 280);
        tabelaPrecosUpgrade.put(4, 400);
        tabelaPrecosUpgrade.put(5, 550);
    }
    

    public void adicionarAoCatalogo(Componente componente) {
        if (componente == null) throw new IllegalArgumentException("Componente inválido.");
        catalogoComponentes.add(componente);
    }

    public List<Componente> listarDisponiveis() {
        return Collections.unmodifiableList(catalogoComponentes);
    }

    public void comprarComponente(Jogador jogador, Componente item) throws SaldoInsuficienteException {
        validarJogadorItem(jogador, item);
        if (!catalogoComponentes.contains(item)) throw new IllegalArgumentException("Peça não encontrada no catálogo.");
        if (jogador.getNivel() < item.getNivelMinimo())
            throw new IllegalArgumentException("O nível do jogador é insuficiente para comprar esta peça.");
        jogador.gastarMoedas(item.getCusto());
        jogador.adicionarComponente(item);
        catalogoComponentes.remove(item);
    }

    public int calcularCustoMelhoria(Componente alvo) {
        if (alvo == null) throw new IllegalArgumentException("Componente inválido.");
        int proximoNivel = alvo.getNivelMelhoria() + 1;
        int custoBase = tabelaPrecosUpgrade.getOrDefault(proximoNivel, 650 + (proximoNivel - 6) * 150);
        return custoBase;
    }

    public void comprarMelhoria(Jogador jogador, Componente alvo) throws SaldoInsuficienteException {
        validarJogadorItem(jogador, alvo);
        if (!jogador.possuiComponente(alvo)) throw new IllegalArgumentException("O jogador não possui esta peça.");
        int custoMelhoria = calcularCustoMelhoria(alvo);
        jogador.gastarMoedas(custoMelhoria);
        alvo.aplicarMelhoria();
        jogador.getVeiculoAtivo().calcularDesempenho();
    }

    private void validarJogadorItem(Jogador jogador, Componente item) {
        if (jogador == null || item == null) throw new IllegalArgumentException("Jogador e componente são obrigatórios.");
    }
}

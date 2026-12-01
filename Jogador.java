import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Jogador implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private Veiculo veiculoAtivo;
    private int moedas;
    private int xp;
    private int nivel;
    private List<Componente> inventarioComponentes;

    
    public Jogador(String nome, Veiculo veiculoInicial) {
        if (nome == null || nome.isBlank() || veiculoInicial == null)
            throw new IllegalArgumentException("Nome e veículo inicial são obrigatórios.");
        this.nome = nome;
        this.veiculoAtivo = veiculoInicial;
        this.moedas = 0;
        this.xp = 0;
        this.nivel = 1;
        this.inventarioComponentes = new ArrayList<>();
    }

    public void adicionarMoedas(int valor) {
        if (valor < 0) throw new IllegalArgumentException("Não é possível adicionar valor negativo.");
        moedas += valor;
    }

    public void gastarMoedas(int valor) throws SaldoInsuficienteException {
        if (valor < 0) throw new IllegalArgumentException("Valor não pode ser negativo.");
        if (moedas < valor) throw new SaldoInsuficienteException("Saldo insuficiente. Necessário: " + valor + ", disponível: " + moedas + ".");
        moedas -= valor;
    }

    public void adicionarXp(int valor) {
        if (valor < 0) throw new IllegalArgumentException("XP não pode ser negativo.");
        xp += valor;
        // A cada 100 XP acumulados, o jogador sobe um nível.
        nivel = 1 + xp / 100;
    }

    public void adicionarComponente(Componente comp) {
        if (comp == null) throw new IllegalArgumentException("Componente inválido.");
        inventarioComponentes.add(comp);
    }

    /** Equipa uma peça compatível e guarda a peça substituída no inventário. */
    public void equiparComponente(Componente comp) {
        if (comp == null || !inventarioComponentes.contains(comp))
            throw new IllegalArgumentException("A peça precisa estar no inventário.");
        if (nivel < comp.getNivelMinimo())
            throw new IllegalArgumentException("Nível insuficiente para equipar esta peça.");

        Componente antiga;
        if (comp instanceof Carroceria) {
            antiga = veiculoAtivo.getCarroceria();
            veiculoAtivo.trocarCarroceria((Carroceria) comp);
        } else if (comp instanceof Motor) {
            antiga = veiculoAtivo.getMotor();
            veiculoAtivo.trocarMotor((Motor) comp);
        } else if (comp instanceof Roda) {
            antiga = veiculoAtivo.getRoda();
            veiculoAtivo.trocarRoda((Roda) comp);
        } else if (comp instanceof Suspensao) {
            antiga = veiculoAtivo.getSuspensao();
            veiculoAtivo.trocarSuspensao((Suspensao) comp);
        } else {
            throw new IllegalArgumentException("Tipo de componente não reconhecido.");
        }
        inventarioComponentes.remove(comp);
        inventarioComponentes.add(antiga);
    }

    public void repararComponente(Componente comp) throws SaldoInsuficienteException {
        if (comp == null || (!inventarioComponentes.contains(comp) && !veiculoAtivo.possuiComponente(comp)))
            throw new IllegalArgumentException("O componente não pertence ao jogador.");
        int custoReparo = comp.calcularCustoReparo();
        gastarMoedas(custoReparo);
        comp.reparar();
    }

    public boolean possuiComponente(Componente comp) {
        return inventarioComponentes.contains(comp) || veiculoAtivo.possuiComponente(comp);
    }

    public void registrarRecorde(String nomePista, double tempo) {
        // O registro de recordes pertence ao módulo de progressão/corridas.
        // Mantido como ponto de integração, pois o UML o associa ao Jogador.
        if (nomePista == null || nomePista.isBlank() || tempo <= 0)
            throw new IllegalArgumentException("Pista ou tempo inválido.");
    }

    public String getNome() { return nome; }
    public Veiculo getVeiculoAtivo() { return veiculoAtivo; }
    public void setVeiculoAtivo(Veiculo veiculoAtivo) {
        if (veiculoAtivo == null) throw new IllegalArgumentException("Veículo inválido.");
        this.veiculoAtivo = veiculoAtivo;
    }
    public int getMoedas() { return moedas; }
    public int getXp() { return xp; }
    public int getNivel() { return nivel; }
    public List<Componente> getInventarioComponentes() { return Collections.unmodifiableList(inventarioComponentes); }
}

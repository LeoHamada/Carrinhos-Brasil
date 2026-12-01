import java.io.Serializable;

/** Classe-base para todas as peças que podem equipar um Veiculo. */
public abstract class Componente implements Compravel, Reparavel, Serializable {
    private static final long serialVersionUID = 1L;

    protected String nome;
    protected int custo;
    protected int nivelMinimo;
    protected int nivelMelhoria;
    protected double peso;
    protected double durabilidade;
    protected double durabilidadeMaxima;

    // Contribuições da peça para os atributos finais do veículo.
    protected double velocidadeMaxima;
    protected double aceleracao;
    protected double dirigibilidade;
    protected double aderencia;
    protected double estabilidade;

    protected Componente(String nome, int custo, int nivelMinimo, double peso) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome da peça não pode ser vazio.");
        if (custo < 0 || nivelMinimo < 1 || peso < 0) throw new IllegalArgumentException("Custo, nível ou peso inválido.");
        this.nome = nome;
        this.custo = custo;
        this.nivelMinimo = nivelMinimo;
        this.peso = peso;
        this.nivelMelhoria = 0;
        this.durabilidadeMaxima = 100.0;
        this.durabilidade = durabilidadeMaxima;
    }

    protected void configurarDesempenho(double velocidade, double aceleracao,
            double dirigibilidade, double aderencia, double estabilidade) {
        this.velocidadeMaxima = velocidade;
        this.aceleracao = aceleracao;
        this.dirigibilidade = dirigibilidade;
        this.aderencia = aderencia;
        this.estabilidade = estabilidade;
    }

    /** Aplica desgaste. O valor recebido representa pontos de durabilidade perdidos. */
    public void desgastar(double valor) {
        if (valor < 0) throw new IllegalArgumentException("O desgaste não pode ser negativo.");
        durabilidade = Math.max(0.0, durabilidade - valor);
    }

    @Override
    public int calcularCustoReparo() {
        double perdida = durabilidadeMaxima - durabilidade;
        if (perdida <= 0) return 0;
        return (int) Math.ceil(custo * 0.5 * perdida / durabilidadeMaxima);
    }

    @Override
    public void reparar() {
        durabilidade = durabilidadeMaxima;
    }

    @Override
    public boolean estaQuebrada() {
        return durabilidade <= 0.0;
    }

    /** A melhoria aumenta em 5% as contribuições de desempenho da peça. */
    protected void aplicarMelhoriaBase() {
        nivelMelhoria++;
        velocidadeMaxima *= 1.05;
        aceleracao *= 1.05;
        dirigibilidade *= 1.05;
        aderencia *= 1.05;
        estabilidade *= 1.05;
    }

    public abstract void aplicarMelhoria();

    
    @Override public String getNome() { return nome; }
    @Override public int getCusto() { return custo; }
    @Override public int getNivelMinimo() { return nivelMinimo; }
    public int getNivelMelhoria() { return nivelMelhoria; }
    public double getPeso() { return peso; }
    @Override public double getDurabilidade() { return durabilidade; }
    public double getDurabilidadeMaxima() { return durabilidadeMaxima; }
    public double getVelocidadeMaxima() { return velocidadeMaxima; }
    public double getAceleracao() { return aceleracao; }
    public double getDirigibilidade() { return dirigibilidade; }
    public double getAderencia() { return aderencia; }
    public double getEstabilidade() { return estabilidade; }
}

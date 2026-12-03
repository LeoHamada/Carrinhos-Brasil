package br.unicamp.ic.mc322.model;


import java.io.Serializable;

/**
 * Classe-base abstrata para todas as peças que podem equipar um {@link Veiculo}.
 * Define atributos comuns de compra, durabilidade, reparo, melhoria e contribuição de desempenho.
 *
 * @author Leonardo Hamada
 */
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

    /**
     * Inicializa os atributos comuns de um componente com durabilidade inicial máxima ({@code 100.0}).
     *
     * @param nome        nome identificador da peça
     * @param custo       custo de aquisição da peça (não negativo)
     * @param nivelMinimo nível mínimo necessário (pelo menos 1)
     * @param peso        peso da peça (não negativo)
     * @throws IllegalArgumentException se o nome for nulo/vazio ou se custo, nível mínimo ou peso forem inválidos
     */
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

    /**
     * Define os valores de contribuição da peça para os atributos de desempenho do veículo.
     *
     * @param velocidade     contribuição para a velocidade máxima
     * @param aceleracao     contribuição para a aceleração
     * @param dirigibilidade contribuição para a dirigibilidade
     * @param aderencia      contribuição para a aderência
     * @param estabilidade   contribuição para a estabilidade
     */
    protected void configurarDesempenho(double velocidade, double aceleracao,
            double dirigibilidade, double aderencia, double estabilidade) {
        this.velocidadeMaxima = velocidade;
        this.aceleracao = aceleracao;
        this.dirigibilidade = dirigibilidade;
        this.aderencia = aderencia;
        this.estabilidade = estabilidade;
    }

    /**
     * Aplica desgaste ao componente, reduzindo sua durabilidade atual até o limite mínimo de {@code 0.0}.
     *
     * @param valor pontos de durabilidade a serem reduzidos (deve ser maior ou igual a zero)
     * @throws IllegalArgumentException se o valor de desgaste for negativo
     */
    public void desgastar(double valor) {
        if (valor < 0) throw new IllegalArgumentException("O desgaste não pode ser negativo.");
        durabilidade = Math.max(0.0, durabilidade - valor);
    }

    /**
     * Calcula o custo de reparo proporcional à durabilidade perdida, correspondente a até 50%
     * do custo original da peça, arredondado para cima.
     *
     * @return custo necessário para restaurar totalmente a peça, ou {@code 0} se não houver desgaste
     */
    @Override
    public int calcularCustoReparo() {
        double perdida = durabilidadeMaxima - durabilidade;
        if (perdida <= 0) return 0;
        return (int) Math.ceil(custo * 0.5 * perdida / durabilidadeMaxima);
    }

    /**
     * Restaura a durabilidade da peça para o seu valor máximo.
     */
    @Override
    public void reparar() {
        durabilidade = durabilidadeMaxima;
    }

    /**
     * Verifica se o componente está quebrado (durabilidade menor ou igual a zero).
     *
     * @return {@code true} se a peça estiver quebrada; {@code false} caso contrário
     */
    @Override
    public boolean estaQuebrada() {
        return durabilidade <= 0.0;
    }

    /**
     * Incrementa o nível de melhoria e aumenta em 5% todas as contribuições de desempenho da peça.
     */
    protected void aplicarMelhoriaBase() {
        nivelMelhoria++;
        velocidadeMaxima *= 1.05;
        aceleracao *= 1.05;
        dirigibilidade *= 1.05;
        aderencia *= 1.05;
        estabilidade *= 1.05;
    }

    /**
     * Aplica uma melhoria específica de cada tipo de componente.
     */
    public abstract void aplicarMelhoria();

    /**
     * Retorna o nome da peça.
     *
     * @return nome do componente
     */
    @Override
    public String getNome() { return nome; }

    /**
     * Retorna o custo de aquisição da peça.
     *
     * @return custo do componente
     */
    @Override
    public int getCusto() { return custo; }

    /**
     * Retorna o nível mínimo exigido para a peça.
     *
     * @return nível mínimo
     */
    @Override
    public int getNivelMinimo() { return nivelMinimo; }

    /**
     * Retorna a quantidade de melhorias já aplicadas à peça.
     *
     * @return nível atual de melhoria
     */
    public int getNivelMelhoria() { return nivelMelhoria; }

    /**
     * Retorna o peso da peça.
     *
     * @return peso do componente
     */
    public double getPeso() { return peso; }

    /**
     * Retorna a durabilidade atual da peça.
     *
     * @return durabilidade atual
     */
    @Override
    public double getDurabilidade() { return durabilidade; }

    /**
     * Retorna a durabilidade máxima da peça.
     *
     * @return durabilidade máxima
     */
    public double getDurabilidadeMaxima() { return durabilidadeMaxima; }

    /**
     * Retorna a contribuição da peça para a velocidade máxima.
     *
     * @return velocidade máxima fornecida
     */
    public double getVelocidadeMaxima() { return velocidadeMaxima; }

    /**
     * Retorna a contribuição da peça para a aceleração.
     *
     * @return aceleração fornecida
     */
    public double getAceleracao() { return aceleracao; }

    /**
     * Retorna a contribuição da peça para a dirigibilidade.
     *
     * @return dirigibilidade fornecida
     */
    public double getDirigibilidade() { return dirigibilidade; }

    /**
     * Retorna a contribuição da peça para a aderência.
     *
     * @return aderência fornecida
     */
    public double getAderencia() { return aderencia; }

    /**
     * Retorna a contribuição da peça para a estabilidade.
     *
     * @return estabilidade fornecida
     */
    public double getEstabilidade() { return estabilidade; }
}
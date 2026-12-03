package br.unicamp.ic.mc322.model;

/**
 * Representa a carroceria de um veículo, definindo seu modelo brasileiro e
 * características aerodinâmicas que influenciam o desempenho geral.
 *
 * @author Leonardo Hamada
 */
public class Carroceria extends Componente {
    private static final long serialVersionUID = 1L;
    private String modeloBrasileiro;
    private double aerodinamica;

    /**
     * Cria uma nova carroceria com índice de aerodinâmica padrão ({@code 1.0}).
     *
     * @param nome     nome identificador da carroceria
     * @param modelo   nome do modelo brasileiro associado à carroceria
     * @param custo    valor de compra da peça
     * @param nivelMin nível mínimo exigido para utilização ou compra
     * @param peso     peso da carroceria
     * @throws IllegalArgumentException se algum dos parâmetros fornecidos for inválido
     */
    public Carroceria(String nome, String modelo, int custo, int nivelMin, double peso) {
        this(nome, modelo, 1.0, custo, nivelMin, peso);
    }

    /**
     * Cria uma nova carroceria com aerodinâmica personalizada e configura suas
     * contribuições de desempenho.
     *
     * @param nome         nome identificador da carroceria
     * @param modelo       nome do modelo brasileiro associado à carroceria
     * @param aerodinamica índice de aerodinâmica (deve ser maior ou igual a zero)
     * @param custo        valor de compra da peça
     * @param nivelMin     nível mínimo exigido para utilização ou compra
     * @param peso         peso da carroceria
     * @throws IllegalArgumentException se o modelo for nulo/vazio, a aerodinâmica for negativa
     *                                  ou os parâmetros base do componente forem inválidos
     */
    public Carroceria(String nome, String modelo, double aerodinamica, int custo, int nivelMin, double peso) {
        super(nome, custo, nivelMin, peso);
        if (modelo == null || modelo.isBlank()) throw new IllegalArgumentException("Modelo brasileiro inválido.");
        if (aerodinamica < 0) throw new IllegalArgumentException("Aerodinâmica não pode ser negativa.");
        this.modeloBrasileiro = modelo;
        this.aerodinamica = aerodinamica;
        configurarDesempenho(5 + aerodinamica * 4, 2, 5 + aerodinamica * 2, 2, 7);
    }

    /**
     * Aplica a melhoria base do componente e aumenta o índice de aerodinâmica em 8%.
     */
    @Override
    public void aplicarMelhoria() {
        aplicarMelhoriaBase();
        aerodinamica *= 1.08;
    }

    /**
     * Retorna o modelo brasileiro da carroceria.
     *
     * @return nome do modelo brasileiro
     */
    public String getModeloBrasileiro() { return modeloBrasileiro; }

    /**
     * Retorna o índice atual de aerodinâmica da carroceria.
     *
     * @return valor da aerodinâmica
     */
    public double getAerodinamica() { return aerodinamica; }
}

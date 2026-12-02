package br.unicamp.ic.mc322.model;


/**
 * Representa o conjunto de rodas de um veículo, com foco nas contribuições de
 * aderência e dirigibilidade.
 *
 * @author Leonardo Hamada
 */
public class Roda extends Componente {
    private static final long serialVersionUID = 1L;
    private String tipoPneu;
    private int aro;

    /**
     * Cria uma nova roda com peso padrão de {@code 12.0}.
     * Construtor compatível com a assinatura apresentada no diagrama UML.
     *
     * @param nome     nome identificador da roda
     * @param tipoPneu descrição do tipo de pneu
     * @param aro      tamanho do aro da roda (deve ser maior que zero)
     * @param custo    valor de compra da peça
     * @param nivelMin nível mínimo exigido
     * @throws IllegalArgumentException se algum dos parâmetros fornecidos for inválido
     */
    public Roda(String nome, String tipoPneu, int aro, int custo, int nivelMin) {
        this(nome, tipoPneu, aro, custo, nivelMin, 12.0);
    }

    /**
     * Cria uma nova roda com peso especificado e configura suas contribuições de desempenho.
     *
     * @param nome     nome identificador da roda
     * @param tipoPneu descrição do tipo de pneu (não pode ser nulo ou vazio)
     * @param aro      tamanho do aro da roda (deve ser maior que zero)
     * @param custo    valor de compra da peça
     * @param nivelMin nível mínimo exigido
     * @param peso     peso do conjunto de rodas
     * @throws IllegalArgumentException se o tipo de pneu for nulo/vazio, o aro não for positivo
     *                                  ou os parâmetros base do componente forem inválidos
     */
    public Roda(String nome, String tipoPneu, int aro, int custo, int nivelMin, double peso) {
        super(nome, custo, nivelMin, peso);
        if (tipoPneu == null || tipoPneu.isBlank() || aro <= 0) throw new IllegalArgumentException("Tipo de pneu ou aro inválido.");
        this.tipoPneu = tipoPneu;
        this.aro = aro;
        configurarDesempenho(2, 2, 9, 13, 5);
    }

    /**
     * Aplica a melhoria base do componente, representando um composto de pneu mais eficiente
     * sem alterar o tamanho do aro.
     */
    @Override
    public void aplicarMelhoria() {
        aplicarMelhoriaBase();
        // A melhoria representa um composto de pneu mais eficiente; o aro não muda.
    }

    /**
     * Retorna o tipo de pneu utilizado na roda.
     *
     * @return tipo de pneu
     */
    public String getTipoPneu() { return tipoPneu; }

    /**
     * Retorna o tamanho do aro da roda.
     *
     * @return medida do aro
     */
    public int getAro() { return aro; }
}
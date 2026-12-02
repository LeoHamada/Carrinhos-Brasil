package br.unicamp.ic.mc322.model;


/**
 * Representa o sistema de suspensão de um veículo, contribuindo principalmente
 * para a estabilidade e a dirigibilidade.
 *
 * @author Leonardo Hamada
 */
public class Suspensao extends Componente {
    private static final long serialVersionUID = 1L;
    private double rigidez;
    private double alturaSolo;

    /**
     * Cria uma nova suspensão com altura do solo padrão de {@code 15.0} e peso padrão de {@code 18.0}.
     * Construtor compatível com a assinatura apresentada no diagrama UML.
     *
     * @param nome     nome identificador da suspensão
     * @param rigidez  índice de rigidez da suspensão (deve ser maior que zero)
     * @param custo    valor de compra da peça
     * @param nivelMin nível mínimo exigido
     * @throws IllegalArgumentException se algum dos parâmetros fornecidos for inválido
     */
    public Suspensao(String nome, double rigidez, int custo, int nivelMin) {
        this(nome, rigidez, 15.0, custo, nivelMin, 18.0);
    }

    /**
     * Cria uma nova suspensão com altura do solo e peso especificados, configurando
     * suas contribuições de desempenho.
     *
     * @param nome       nome identificador da suspensão
     * @param rigidez    índice de rigidez da suspensão (deve ser maior que zero)
     * @param alturaSolo altura em relação ao solo (não pode ser negativa)
     * @param custo      valor de compra da peça
     * @param nivelMin   nível mínimo exigido
     * @param peso       peso da suspensão
     * @throws IllegalArgumentException se a rigidez não for positiva, a altura do solo for negativa
     *                                  ou os parâmetros base do componente forem inválidos
     */
    public Suspensao(String nome, double rigidez, double alturaSolo, int custo, int nivelMin, double peso) {
        super(nome, custo, nivelMin, peso);
        if (rigidez <= 0 || alturaSolo < 0) throw new IllegalArgumentException("Rigidez ou altura do solo inválida.");
        this.rigidez = rigidez;
        this.alturaSolo = alturaSolo;
        configurarDesempenho(1, 3, 12, 7, 13);
    }

    /**
     * Aplica a melhoria base do componente e aumenta a rigidez em 7%, mantendo a altura do solo inalterada.
     */
    @Override
    public void aplicarMelhoria() {
        aplicarMelhoriaBase();
        rigidez *= 1.07;
        // A altura é mantida: a melhoria otimiza a resposta da suspensão.
    }

    /**
     * Retorna o índice atual de rigidez da suspensão.
     *
     * @return valor da rigidez
     */
    public double getRigidez() { return rigidez; }

    /**
     * Retorna a altura da suspensão em relação ao solo.
     *
     * @return altura do solo
     */
    public double getAlturaSolo() { return alturaSolo; }
}
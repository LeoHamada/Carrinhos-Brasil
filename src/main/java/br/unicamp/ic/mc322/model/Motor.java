package br.unicamp.ic.mc322.model;


/**
 * Representa o motor de um veículo, responsável principalmente pelas contribuições
 * de velocidade máxima e aceleração com base em sua potência e torque.
 *
 * @author Leonardo Hamada
 */
public class Motor extends Componente {
    private static final long serialVersionUID = 1L;
    private int potenciaCv;
    private double torque;

    /**
     * Cria um novo motor calculando automaticamente o torque padrão como 75% da potência em cavalos.
     *
     * @param nome       nome identificador do motor
     * @param potenciaCv potência do motor em cavalos-vapor (deve ser positiva)
     * @param custo      valor de compra da peça
     * @param nivelMin   nível mínimo exigido
     * @param peso       peso do motor
     * @throws IllegalArgumentException se algum dos parâmetros fornecidos for inválido
     */
    public Motor(String nome, int potenciaCv, int custo, int nivelMin, double peso) {
        this(nome, potenciaCv, potenciaCv * 0.75, custo, nivelMin, peso);
    }

    /**
     * Cria um novo motor com potência e torque explícitos, configurando suas contribuições
     * de desempenho.
     *
     * @param nome       nome identificador do motor
     * @param potenciaCv potência do motor em cavalos-vapor (deve ser maior que zero)
     * @param torque     torque do motor (deve ser maior que zero)
     * @param custo      valor de compra da peça
     * @param nivelMin   nível mínimo exigido
     * @param peso       peso do motor
     * @throws IllegalArgumentException se potência ou torque não forem positivos, ou se os
     *                                  parâmetros base do componente forem inválidos
     */
    public Motor(String nome, int potenciaCv, double torque, int custo, int nivelMin, double peso) {
        super(nome, custo, nivelMin, peso);
        if (potenciaCv <= 0 || torque <= 0) throw new IllegalArgumentException("Potência e torque devem ser positivos.");
        this.potenciaCv = potenciaCv;
        this.torque = torque;
        configurarDesempenho(potenciaCv * 0.55, potenciaCv * 0.65, 1, 1, 2);
    }

    /**
     * Aplica a melhoria base do componente e aumenta a potência (arredondada para cima)
     * e o torque do motor em 8%.
     */
    @Override
    public void aplicarMelhoria() {
        aplicarMelhoriaBase();
        potenciaCv = (int) Math.ceil(potenciaCv * 1.08);
        torque *= 1.08;
    }

    /**
     * Retorna a potência atual do motor em cavalos-vapor (CV).
     *
     * @return potência em CV
     */
    public int getPotenciaCv() { return potenciaCv; }

    /**
     * Retorna o torque atual do motor.
     *
     * @return valor do torque
     */
    public double getTorque() { return torque; }
}
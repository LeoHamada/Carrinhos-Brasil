package br.unicamp.ic.mc322.model;


import java.io.Serializable;

/**
 * Representa um veículo composto obrigatoriamente por uma peça de cada categoria
 * ({@link Carroceria}, {@link Motor}, {@link Roda} e {@link Suspensao}), consolidando
 * seus atributos de desempenho, peso total e desgaste em corridas.
 *
 * @author Leonardo Hamada
 */
public class Veiculo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Carroceria carroceria;
    private Motor motor;
    private Roda roda;
    private Suspensao suspensao;

    private double velocidadeMaximaTotal;
    private double aceleracaoTotal;
    private double dirigibilidadeTotal;
    private double aderenciaTotal;
    private double estabilidadeTotal;
    private double pesoTotal;

    /**
     * Constrói um veículo com todas as peças obrigatórias e calcula seu desempenho inicial.
     *
     * @param carroceria carroceria equipada no veículo
     * @param motor      motor equipado no veículo
     * @param roda       conjunto de rodas equipado no veículo
     * @param susp       suspensão equipada no veículo
     * @throws IllegalArgumentException se qualquer um dos componentes informados for {@code null}
     */
    public Veiculo(Carroceria carroceria, Motor motor, Roda roda, Suspensao susp) {
        if (carroceria == null || motor == null || roda == null || susp == null)
            throw new IllegalArgumentException("O veículo precisa de carroceria, motor, rodas e suspensão.");
        this.carroceria = carroceria;
        this.motor = motor;
        this.roda = roda;
        this.suspensao = susp;
        calcularDesempenho();
    }

    /**
     * Recalcula todos os atributos totais de desempenho e o peso total do veículo com base
     * nas peças atualmente equipadas. O peso total aplica um fator redutor sobre a velocidade
     * máxima e a aceleração.
     */
    public final void calcularDesempenho() {
        Componente[] pecas = { carroceria, motor, roda, suspensao };
        velocidadeMaximaTotal = aceleracaoTotal = dirigibilidadeTotal = aderenciaTotal = estabilidadeTotal = pesoTotal = 0;
        for (Componente p : pecas) {
            velocidadeMaximaTotal += p.getVelocidadeMaxima();
            aceleracaoTotal += p.getAceleracao();
            dirigibilidadeTotal += p.getDirigibilidade();
            aderenciaTotal += p.getAderencia();
            estabilidadeTotal += p.getEstabilidade();
            pesoTotal += p.getPeso();
        }
        // O peso reduz levemente os indicadores de velocidade e aceleração.
        double fatorPeso = 100.0 / (100.0 + pesoTotal);
        velocidadeMaximaTotal *= fatorPeso;
        aceleracaoTotal *= fatorPeso;
    }

    /**
     * Substitui a carroceria equipada e recalcula o desempenho do veículo.
     *
     * @param nova nova carroceria a ser equipada
     * @throws IllegalArgumentException se {@code nova} for {@code null}
     */
    public void trocarCarroceria(Carroceria nova) {
        if (nova == null) throw new IllegalArgumentException("Carroceria inválida.");
        carroceria = nova; calcularDesempenho();
    }

    /**
     * Substitui o motor equipado e recalcula o desempenho do veículo.
     *
     * @param novo novo motor a ser equipado
     * @throws IllegalArgumentException se {@code novo} for {@code null}
     */
    public void trocarMotor(Motor novo) {
        if (novo == null) throw new IllegalArgumentException("Motor inválido.");
        motor = novo; calcularDesempenho();
    }

    /**
     * Substitui o conjunto de rodas equipado e recalcula o desempenho do veículo.
     *
     * @param nova nova roda a ser equipada
     * @throws IllegalArgumentException se {@code nova} for {@code null}
     */
    public void trocarRoda(Roda nova) {
        if (nova == null) throw new IllegalArgumentException("Roda inválida.");
        roda = nova; calcularDesempenho();
    }

    /**
     * Substitui a suspensão equipada e recalcula o desempenho do veículo.
     *
     * @param nova nova suspensão a ser equipada
     * @throws IllegalArgumentException se {@code nova} for {@code null}
     */
    public void trocarSuspensao(Suspensao nova) {
        if (nova == null) throw new IllegalArgumentException("Suspensão inválida.");
        suspensao = nova; calcularDesempenho();
    }

    /**
     * Aplica desgaste equivalente a {@code 5.0 * fatorPista} em todos os componentes do veículo
     * após uma corrida.
     *
     * @param fatorPista multiplicador de desgaste da pista (deve ser não negativo; {@code 1.0} representa desgaste padrão)
     * @throws IllegalArgumentException se {@code fatorPista} for negativo
     */
    public void aplicarDesgasteCorrida(double fatorPista) {
        if (fatorPista < 0) throw new IllegalArgumentException("Fator de pista não pode ser negativo.");
        double desgaste = 5.0 * fatorPista;
        carroceria.desgastar(desgaste);
        motor.desgastar(desgaste);
        roda.desgastar(desgaste);
        suspensao.desgastar(desgaste);
    }

    /**
     * Verifica se ao menos uma das peças equipadas no veículo está quebrada.
     *
     * @return {@code true} se alguma peça estiver quebrada; {@code false} caso todas estejam operacionais
     */
    public boolean temPecaQuebrada() {
        return carroceria.estaQuebrada() || motor.estaQuebrada() || roda.estaQuebrada() || suspensao.estaQuebrada();
    }

    /**
     * Verifica se uma instância específica de componente está atualmente equipada no veículo.
     *
     * @param componente componente a ser verificado
     * @return {@code true} se o componente fizer parte do veículo; {@code false} caso contrário
     */
    public boolean possuiComponente(Componente componente) {
        return componente != null && (carroceria == componente || motor == componente || roda == componente || suspensao == componente);
    }

    /**
     * Retorna a carroceria atualmente equipada.
     *
     * @return carroceria do veículo
     */
    public Carroceria getCarroceria() { return carroceria; }

    /**
     * Retorna o motor atualmente equipado.
     *
     * @return motor do veículo
     */
    public Motor getMotor() { return motor; }

    /**
     * Retorna o conjunto de rodas atualmente equipado.
     *
     * @return roda do veículo
     */
    public Roda getRoda() { return roda; }

    /**
     * Retorna a suspensão atualmente equipada.
     *
     * @return suspensão do veículo
     */
    public Suspensao getSuspensao() { return suspensao; }

    /**
     * Retorna a velocidade máxima total calculada do veículo.
     *
     * @return velocidade máxima total
     */
    public double getVelocidadeMaximaTotal() { return velocidadeMaximaTotal; }

    /**
     * Retorna a aceleração total calculada do veículo.
     *
     * @return aceleração total
     */
    public double getAceleracaoTotal() { return aceleracaoTotal; }

    /**
     * Retorna a dirigibilidade total calculada do veículo.
     *
     * @return dirigibilidade total
     */
    public double getDirigibilidadeTotal() { return dirigibilidadeTotal; }

    /**
     * Retorna a aderência total calculada do veículo.
     *
     * @return aderência total
     */
    public double getAderenciaTotal() { return aderenciaTotal; }

    /**
     * Retorna a estabilidade total calculada do veículo.
     *
     * @return estabilidade total
     */
    public double getEstabilidadeTotal() { return estabilidadeTotal; }

    /**
     * Retorna a soma dos pesos de todos os componentes equipados no veículo.
     *
     * @return peso total do veículo
     */
    public double getPesoTotal() { return pesoTotal; }
}
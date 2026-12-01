import java.io.Serializable;

/** Veículo composto obrigatoriamente por uma peça de cada categoria. */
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

    public Veiculo(Carroceria carroceria, Motor motor, Roda roda, Suspensao susp) {
        if (carroceria == null || motor == null || roda == null || susp == null)
            throw new IllegalArgumentException("O veículo precisa de carroceria, motor, rodas e suspensão.");
        this.carroceria = carroceria;
        this.motor = motor;
        this.roda = roda;
        this.suspensao = susp;
        calcularDesempenho();
    }
    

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

    public void trocarCarroceria(Carroceria nova) {
        if (nova == null) throw new IllegalArgumentException("Carroceria inválida.");
        carroceria = nova; calcularDesempenho();
    }
    public void trocarMotor(Motor novo) {
        if (novo == null) throw new IllegalArgumentException("Motor inválido.");
        motor = novo; calcularDesempenho();
    }
    public void trocarRoda(Roda nova) {
        if (nova == null) throw new IllegalArgumentException("Roda inválida.");
        roda = nova; calcularDesempenho();
    }
    public void trocarSuspensao(Suspensao nova) {
        if (nova == null) throw new IllegalArgumentException("Suspensão inválida.");
        suspensao = nova; calcularDesempenho();
    }

    /** fatorPista deve ser não negativo; 1.0 representa desgaste padrão. */
    public void aplicarDesgasteCorrida(double fatorPista) {
        if (fatorPista < 0) throw new IllegalArgumentException("Fator de pista não pode ser negativo.");
        double desgaste = 5.0 * fatorPista;
        carroceria.desgastar(desgaste);
        motor.desgastar(desgaste);
        roda.desgastar(desgaste);
        suspensao.desgastar(desgaste);
    }

    public boolean temPecaQuebrada() {
        return carroceria.estaQuebrada() || motor.estaQuebrada() || roda.estaQuebrada() || suspensao.estaQuebrada();
    }

    public boolean possuiComponente(Componente componente) {
        return componente != null && (carroceria == componente || motor == componente || roda == componente || suspensao == componente);
    }

    public Carroceria getCarroceria() { return carroceria; }
    public Motor getMotor() { return motor; }
    public Roda getRoda() { return roda; }
    public Suspensao getSuspensao() { return suspensao; }
    public double getVelocidadeMaximaTotal() { return velocidadeMaximaTotal; }
    public double getAceleracaoTotal() { return aceleracaoTotal; }
    public double getDirigibilidadeTotal() { return dirigibilidadeTotal; }
    public double getAderenciaTotal() { return aderenciaTotal; }
    public double getEstabilidadeTotal() { return estabilidadeTotal; }
    public double getPesoTotal() { return pesoTotal; }
}

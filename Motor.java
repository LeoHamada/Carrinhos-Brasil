public class Motor extends Componente {
    private static final long serialVersionUID = 1L;
    private int potenciaCv;
    private double torque;

    public Motor(String nome, int potenciaCv, int custo, int nivelMin, double peso) {
        this(nome, potenciaCv, potenciaCv * 0.75, custo, nivelMin, peso);
    }

    public Motor(String nome, int potenciaCv, double torque, int custo, int nivelMin, double peso) {
        super(nome, custo, nivelMin, peso);
        if (potenciaCv <= 0 || torque <= 0) throw new IllegalArgumentException("Potência e torque devem ser positivos.");
        this.potenciaCv = potenciaCv;
        this.torque = torque;
        configurarDesempenho(potenciaCv * 0.55, potenciaCv * 0.65, 1, 1, 2);
    }

    @Override public void aplicarMelhoria() {
        aplicarMelhoriaBase();
        potenciaCv = (int) Math.ceil(potenciaCv * 1.08);
        torque *= 1.08;
    }
    

    public int getPotenciaCv() { return potenciaCv; }
    public double getTorque() { return torque; }
}

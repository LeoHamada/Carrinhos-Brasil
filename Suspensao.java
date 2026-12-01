public class Suspensao extends Componente {
    private static final long serialVersionUID = 1L;
    private double rigidez;
    private double alturaSolo;

    // Construtor compatível com a assinatura apresentada no UML.
    public Suspensao(String nome, double rigidez, int custo, int nivelMin) {
        this(nome, rigidez, 15.0, custo, nivelMin, 18.0);
    }

    public Suspensao(String nome, double rigidez, double alturaSolo, int custo, int nivelMin, double peso) {
        super(nome, custo, nivelMin, peso);
        if (rigidez <= 0 || alturaSolo < 0) throw new IllegalArgumentException("Rigidez ou altura do solo inválida.");
        this.rigidez = rigidez;
        this.alturaSolo = alturaSolo;
        configurarDesempenho(1, 3, 12, 7, 13);
    }

    @Override public void aplicarMelhoria() {
        aplicarMelhoriaBase();
        rigidez *= 1.07;
        // A altura é mantida: a melhoria otimiza a resposta da suspensão.
    }

    public double getRigidez() { return rigidez; }
    public double getAlturaSolo() { return alturaSolo; }
}


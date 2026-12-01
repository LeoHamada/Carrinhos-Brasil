public class Roda extends Componente {
    private static final long serialVersionUID = 1L;
    private String tipoPneu;
    private int aro;

    // Construtor compatível com a assinatura apresentada no UML.
    public Roda(String nome, String tipoPneu, int aro, int custo, int nivelMin) {
        this(nome, tipoPneu, aro, custo, nivelMin, 12.0);
    }

    public Roda(String nome, String tipoPneu, int aro, int custo, int nivelMin, double peso) {
        super(nome, custo, nivelMin, peso);
        if (tipoPneu == null || tipoPneu.isBlank() || aro <= 0) throw new IllegalArgumentException("Tipo de pneu ou aro inválido.");
        this.tipoPneu = tipoPneu;
        this.aro = aro;
        configurarDesempenho(2, 2, 9, 13, 5);
    }

    @Override public void aplicarMelhoria() {
        aplicarMelhoriaBase();
        // A melhoria representa um composto de pneu mais eficiente; o aro não muda.
    }

    public String getTipoPneu() { return tipoPneu; }
    public int getAro() { return aro; }
}


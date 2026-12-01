public class Carroceria extends Componente {
    private static final long serialVersionUID = 1L;
    private String modeloBrasileiro;
    private double aerodinamica;

    public Carroceria(String nome, String modelo, int custo, int nivelMin, double peso) {
        this(nome, modelo, 1.0, custo, nivelMin, peso);
    }

    public Carroceria(String nome, String modelo, double aerodinamica, int custo, int nivelMin, double peso) {
        super(nome, custo, nivelMin, peso);
        if (modelo == null || modelo.isBlank()) throw new IllegalArgumentException("Modelo brasileiro inválido.");
        if (aerodinamica < 0) throw new IllegalArgumentException("Aerodinâmica não pode ser negativa.");
        this.modeloBrasileiro = modelo;
        this.aerodinamica = aerodinamica;
        
        configurarDesempenho(5 + aerodinamica * 4, 2, 5 + aerodinamica * 2, 2, 7);
    }

    @Override public void aplicarMelhoria() {
        aplicarMelhoriaBase();
        aerodinamica *= 1.08;
    }

    public String getModeloBrasileiro() { return modeloBrasileiro; }
    public double getAerodinamica() { return aerodinamica; }
}

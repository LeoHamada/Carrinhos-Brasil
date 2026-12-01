import java.io.Serializable;

public class Piloto implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private Veiculo veiculoAtivo;

    public Piloto(String nome, Veiculo veiculoAtivo) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Nome do piloto inválido.");
        this.nome = nome;
        this.veiculoAtivo = veiculoAtivo;
    }
    

    public String getNome() { return nome; }
    public Veiculo getVeiculoAtivo() { return veiculoAtivo; }
    public void setVeiculoAtivo(Veiculo veiculoAtivo) { this.veiculoAtivo = veiculoAtivo; }
}

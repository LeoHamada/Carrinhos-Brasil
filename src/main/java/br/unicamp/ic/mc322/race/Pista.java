package br.unicamp.ic.mc322.race;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um circuito de corrida: o terreno, o tamanho da volta, o número
 * de voltas e os modificadores que o terreno aplica ao desempenho do veículo.
 * Também define os waypoints (pontos de referência) que formam o traçado:
 * um círculo padrão ou um traçado personalizado (ver {@link Tracados}).
 *
 * @author Júlio
 * @version 1.1
 */
public class Pista {

    /** Quantidade de waypoints gerados para o traçado padrão. */
    private static final int QTD_WAYPOINTS = 24;

    private String nome;
    private TipoTerreno tipoTerreno;
    private double comprimentoVolta;
    private int numeroVoltas;
    private double fatorDesgaste;
    private double modificadorVelocidade;
    private double modificadorAderencia;
    private List<double[]> waypoints;
    private MascaraPista mascara;

    /**
     * Cria uma pista com traçado circular padrão.
     *
     * @param nome    nome da pista
     * @param terreno tipo de terreno da pista
     * @param comp    comprimento de uma volta
     * @param voltas  número de voltas da corrida
     */
    public Pista(String nome, TipoTerreno terreno, double comp, int voltas) {
        this(nome, terreno, comp, voltas, null);
    }

    /**
     * Cria uma pista com um traçado personalizado. Os pontos são centralizados
     * e reescalados para que o perímetro do traçado seja igual ao comprimento da volta.
     * Se o traçado for nulo ou tiver menos de 3 pontos, usa o círculo padrão.
     *
     * @param nome    nome da pista
     * @param terreno tipo de terreno da pista
     * @param comp    comprimento de uma volta
     * @param voltas  número de voltas da corrida
     * @param tracado pontos {x, y} do traçado, em ordem, o primeiro sendo a largada
     */
    public Pista(String nome, TipoTerreno terreno, double comp, int voltas, double[][] tracado) {
        this.nome = nome;
        this.tipoTerreno = terreno;
        this.comprimentoVolta = comp;
        this.numeroVoltas = voltas;
        this.waypoints = new ArrayList<>();

        definirParametrosDoTerreno();
        if (tracado != null && tracado.length >= 3) {
            usarTracado(tracado);
        } else {
            gerarWaypoints();
        }
    }

    /**
     * Define o fator de desgaste e os modificadores de velocidade e aderência
     * de acordo com o tipo de terreno.
     */
    private void definirParametrosDoTerreno() {
        switch (tipoTerreno) {
            case ASFALTO:
                this.fatorDesgaste = 1.2;
                this.modificadorVelocidade = 1.0;
                this.modificadorAderencia = 1.0;
                break;
            case TERRA:
                this.fatorDesgaste = 1.67;
                this.modificadorVelocidade = 0.7;
                this.modificadorAderencia = 0.7;
                break;
            case URBANO:
                this.fatorDesgaste = 1.35;
                this.modificadorVelocidade = 0.94;
                this.modificadorAderencia = 0.95;
                break;
            case SUBIDA:
                this.fatorDesgaste = 1.45;
                this.modificadorVelocidade = 0.75;
                this.modificadorAderencia = 0.8;
                break;
            case FLORESTA:
                this.fatorDesgaste = 1.8;
                this.modificadorVelocidade = 0.65;
                this.modificadorAderencia = 0.65;
                break;
        }
    }

    /**
     * Gera um traçado circular: distribui {@link #QTD_WAYPOINTS} pontos
     * igualmente espaçados ao redor de um círculo cujo perímetro é igual ao
     * comprimento da volta. Cada waypoint é um vetor {x, y}.
     */
    private void gerarWaypoints() {
        double raio = comprimentoVolta / (2 * Math.PI);
        for (int i = 0; i < QTD_WAYPOINTS; i++) {
            double angulo = 2 * Math.PI * i / QTD_WAYPOINTS;
            double x = raio * Math.cos(angulo);
            double y = raio * Math.sin(angulo);
            waypoints.add(new double[] {x, y});
        }
    }

    /**
     * Usa um traçado personalizado: centraliza os pontos na origem e os
     * reescala para que o perímetro (fechando do último ao primeiro ponto)
     * seja igual ao comprimento da volta.
     *
     * @param tracado pontos {x, y} do traçado, em ordem
     */
    private void usarTracado(double[][] tracado) {
        double somaX = 0;
        double somaY = 0;
        for (double[] p : tracado) {
            somaX += p[0];
            somaY += p[1];
        }
        double centroX = somaX / tracado.length;
        double centroY = somaY / tracado.length;

        double perimetro = 0;
        for (int i = 0; i < tracado.length; i++) {
            double[] a = tracado[i];
            double[] b = tracado[(i + 1) % tracado.length];
            perimetro += Math.hypot(b[0] - a[0], b[1] - a[1]);
        }
        if (perimetro <= 0) {
            gerarWaypoints();
            return;
        }

        double escala = comprimentoVolta / perimetro;
        for (double[] p : tracado) {
            waypoints.add(new double[] {(p[0] - centroX) * escala, (p[1] - centroY) * escala});
        }
    }

    /** @return o nome da pista */
    public String getNome() {
        return nome;
    }

    /** @return o tipo de terreno da pista */
    public TipoTerreno getTipoTerreno() {
        return tipoTerreno;
    }

    /**
     * Acréscimo ao UML: a Corrida precisa do tamanho da volta para calcular o progresso.
     *
     * @return o comprimento de uma volta
     */
    public double getComprimentoVolta() {
        return comprimentoVolta;
    }

    /** @return o número de voltas da corrida */
    public int getNumeroVoltas() {
        return numeroVoltas;
    }

    /** @return o multiplicador de desgaste das peças neste terreno */
    public double getFatorDesgaste() {
        return fatorDesgaste;
    }

    /** @return o multiplicador aplicado à velocidade máxima do veículo */
    public double getModificadorVelocidade() {
        return modificadorVelocidade;
    }

    /** @return o multiplicador aplicado à aderência do veículo */
    public double getModificadorAderencia() {
        return modificadorAderencia;
    }

    /** @return a lista de waypoints do traçado, cada um no formato {x, y} */
    public List<double[]> getWaypoints() {
        return waypoints;
    }

    /**
  * Gera e associa a máscara binária de colisão a partir da imagem da pista.
  *
  * @param caminhoRecursoImagem caminho do recurso da imagem (ex.: {@code /imagens/pistas/pista_unicamp.jpg})
  */
 public void carregarMascara(String caminhoRecursoImagem) {
     this.mascara = MascaraPista.gerar(caminhoRecursoImagem, this);
 }

 /**
  * Indica se a coordenada informada está dentro da área trafegável da pista.
  *
  * @param x coordenada X no espaço da pista
  * @param y coordenada Y no espaço da pista
  * @return {@code true} se o ponto for trafegável ou se não houver máscara ativa
  */
 public boolean estaNaPista(double x, double y) {
     return mascara == null || mascara.estaNaPista(x, y);
 }

 /** @return {@code true} se a pista possui máscara binária ativa */
 public boolean temMascaraAtiva() {
     return mascara != null && mascara.isAtiva();
 }

 /** @return a máscara binária associada à pista, ou {@code null} se não carregada */
 public MascaraPista getMascara() {
     return mascara;
 }

 /** @return bytes do PNG de destaque do traçado binarizado, ou array vazio */
 public byte[] getOverlayMascaraPng() {
     return temMascaraAtiva() ? mascara.getOverlayPng() : new byte[0];
 }
}
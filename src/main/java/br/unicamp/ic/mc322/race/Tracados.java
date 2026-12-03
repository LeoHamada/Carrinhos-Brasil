package br.unicamp.ic.mc322.race;

/**
 * Traçados (waypoints) das pistas, extraídos dos esboços desenhados pelo grupo.
 * Cada ponto é {x, y} em unidades arbitrárias; a {@link Pista} centraliza e
 * reescala o traçado para o comprimento de volta desejado. O eixo y cresce para baixo,
 * como na tela. O primeiro ponto de cada traçado é a linha de largada.
 *
 * @author Júlio
 */
public final class Tracados {

    private Tracados() {
    }

/** Percurso pelo campus da Unicamp alinhado à imagem pista_unicamp.jpg. */
    public static final double[][] UNICAMP = {
        // Reta da largada (faixa quadriculada embaixo, seguindo para a direita)
        {465.0, 491.0}, {550.0, 491.0}, {635.0, 491.0}, {715.0, 486.0},
        // Curva sudeste subindo pela direita
        {785.0, 460.0}, {845.0, 415.0}, {892.0, 355.0}, {912.0, 290.0},
        {912.0, 225.0}, {895.0, 170.0},
        // Curva nordeste entrando no trecho superior
        {848.0, 138.0}, {790.0, 142.0}, {730.0, 168.0}, {662.0, 186.0},
        {590.0, 190.0}, {520.0, 186.0},
        // Subida da chicane central para o topo esquerdo
        {462.0, 164.0}, {422.0, 122.0}, {375.0, 88.0}, {308.0, 77.0},
        {242.0, 85.0}, {198.0, 114.0},
        // Descida pelo lado esquerdo
        {184.0, 162.0}, {184.0, 218.0}, {154.0, 254.0}, {104.0, 280.0},
        // Cotovelo extremo esquerdo e diagonal de volta à reta principal
        {68.0, 322.0}, {72.0, 372.0}, {112.0, 412.0}, {168.0, 448.0},
        {228.0, 480.0}, {300.0, 491.0}, {385.0, 491.0}
    };

    /** Circuito da Amazônia alinhado à imagem pista_amazonia.jpg. */
    public static final double[][] AMAZONIA = {
        // Reta da largada (faixa quadriculada embaixo, seguindo para a direita)
        {478.0, 444.0}, {565.0, 444.0}, {650.0, 444.0}, {735.0, 444.0}, {808.0, 438.0},
        // Curva sudeste subindo para o miolo direito
        {856.0, 412.0}, {856.0, 382.0}, {805.0, 354.0},
        // Chicane interna da direita
        {730.0, 342.0}, {655.0, 332.0}, {592.0, 310.0}, {568.0, 278.0},
        {605.0, 248.0}, {675.0, 256.0}, {745.0, 274.0}, {820.0, 276.0},
        // Curvão extremo direito subindo para o topo
        {892.0, 252.0}, {942.0, 202.0}, {934.0, 148.0}, {885.0, 110.0},
        {815.0, 95.0}, {745.0, 102.0}, {675.0, 118.0},
        // Ponte de madeira superior e S central
        {608.0, 142.0}, {540.0, 154.0}, {472.0, 144.0}, {422.0, 110.0},
        // Curva superior esquerda
        {382.0, 74.0}, {318.0, 62.0}, {245.0, 72.0}, {175.0, 88.0},
        {126.0, 124.0}, {124.0, 168.0},
        // S do lado esquerdo
        {170.0, 196.0}, {238.0, 206.0}, {302.0, 218.0}, {326.0, 252.0},
        {296.0, 296.0}, {235.0, 322.0}, {168.0, 346.0},
        // Curva inferior esquerda e ponte de madeira inferior até a largada
        {116.0, 384.0}, {112.0, 418.0}, {162.0, 444.0}, {235.0, 444.0},
        {316.0, 444.0}, {400.0, 444.0}
    };
}
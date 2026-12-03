package br.unicamp.ic.mc322.race;

/**
 * Tipos de terreno suportados pelas pistas do jogo. Cada terreno define
 * modificadores próprios de velocidade, aderência e desgaste das peças.
 *
 * @author Júlio
 */
public enum TipoTerreno {
    /** Pista asfaltada de circuito fechado (alta aderência e velocidade). */
    ASFALTO,
    /** Pista de terra batida (baixa aderência e desgaste elevado). */
    TERRA,
    /** Circuito urbano com asfalto irregular. */
    URBANO,
    /** Trecho de subida íngreme com penalidade de velocidade. */
    SUBIDA,
    /** Trilha em área de floresta (menor aderência e maior desgaste). */
    FLORESTA
}
package br.unicamp.ic.mc322.model;


/**
 * Define o contrato para elementos que sofrem desgaste e podem ser reparados.
 *
 * @author Leonardo Hamada
 */
public interface Reparavel {

    /**
     * Calcula o custo necessário para restaurar completamente o item.
     *
     * @return custo do reparo
     */
    int calcularCustoReparo();

    /**
     * Restaura o item para sua condição máxima de durabilidade.
     */
    void reparar();

    /**
     * Retorna o nível atual de durabilidade do item.
     *
     * @return durabilidade atual
     */
    double getDurabilidade();

    /**
     * Indica se o item está quebrado e sem durabilidade utilizável.
     *
     * @return {@code true} se estiver quebrado; {@code false} caso contrário
     */
    boolean estaQuebrada();
}
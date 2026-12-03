package br.unicamp.ic.mc322.model;

/**
 * Define o contrato para itens que podem ser adquiridos na loja do sistema.
 *
 * @author Leonardo Hamada
 */
public interface Compravel {

    /**
     * Retorna o nome de exibição do item comprável.
     *
     * @return nome do item
     */
    String getNome();

    /**
     * Retorna o preço de compra do item.
     *
     * @return custo do item
     */
    int getCusto();

    /**
     * Retorna o nível mínimo necessário para comprar o item.
     *
     * @return nível mínimo exigido
     */
    int getNivelMinimo();
}
package br.unicamp.ic.mc322;

import br.unicamp.ic.mc322.ui.ControladorTelas;

/**
 * Ponto de entrada da aplicação Carrinhos Brasil.
 * Inicializa o controlador de telas e sobe a interface web local do jogo.
 */
public class Main {

    /**
     * Construtor padrão da classe principal.
     */
    public Main() {
    }

    /**
     * Inicia a aplicação Carrinhos Brasil.
     *
     * @param args Argumentos de linha de comando (não utilizados).
     */
    public static void main(String[] args) {
        ControladorTelas controlador = new ControladorTelas();
        controlador.iniciarAplicacao();
    }
}
package br.com.livrariamm.controller;

/** Lançada quando o pedido pede mais do que tem no estoque. Desfaz o pedido inteiro. */
public class EstoqueInsuficienteException extends RuntimeException {

    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}

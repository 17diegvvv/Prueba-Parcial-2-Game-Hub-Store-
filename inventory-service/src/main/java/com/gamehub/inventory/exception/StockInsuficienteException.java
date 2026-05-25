package com.gamehub.inventory.exception;
public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(int disponible, int solicitado) {
        super("Stock insuficiente. Disponible: " + disponible + ", solicitado: " + solicitado);
    }
}

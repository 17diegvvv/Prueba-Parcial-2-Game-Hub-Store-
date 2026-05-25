package com.gamehub.order.exception;
public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(Long productId) {
        super("Stock insuficiente para producto ID: " + productId);
    }
}

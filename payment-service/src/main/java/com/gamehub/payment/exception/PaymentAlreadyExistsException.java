package com.gamehub.payment.exception;
public class PaymentAlreadyExistsException extends RuntimeException {
    public PaymentAlreadyExistsException(Long orderId) {
        super("Ya existe un pago para la orden ID: " + orderId);
    }
}

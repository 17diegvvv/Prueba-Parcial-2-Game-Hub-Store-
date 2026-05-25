package com.gamehub.inventory.exception;
public class InventoryNotFoundException extends RuntimeException {
    public InventoryNotFoundException(Long productId) {
        super("No hay inventario para el producto ID: " + productId);
    }
    public InventoryNotFoundException(Long productId, String bodega) {
        super("Sin inventario para producto " + productId + " en bodega: " + bodega);
    }
}

package com.gamehub.order.dto;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class InventoryDTO {
    private Long id;
    private Long productId;
    private String bodega;
    private Integer stockActual;
    private Integer stockMinimo;
    private boolean bajoStock;
}

package com.gamehub.inventory.dto;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryResponseDTO {
    private Long id;
    private Long productId;
    private String bodega;
    private Integer stockActual;
    private Integer stockMinimo;
    private boolean bajoStock;
    private LocalDateTime updatedAt;
}

package com.gamehub.order.dto;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class StockSalidaRequestDTO {
    private Long productId;
    private String bodega;
    private Integer cantidad;
    private String motivo;
}

package com.gamehub.order.dto;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderItemDTO {
    @NotNull(message = "productId es obligatorio")
    private Long productId;
    @NotNull @Min(value = 1, message = "Cantidad mínima es 1")
    private Integer cantidad;
    @NotNull(message = "precioUnitario es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private BigDecimal precioUnitario;
}

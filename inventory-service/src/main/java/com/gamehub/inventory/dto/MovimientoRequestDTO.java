package com.gamehub.inventory.dto;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MovimientoRequestDTO {
    @NotNull(message = "productId es obligatorio")
    private Long productId;
    @NotBlank(message = "La bodega es obligatoria")
    private String bodega;
    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;
    @Size(max = 255, message = "Motivo demasiado largo")
    private String motivo;
}

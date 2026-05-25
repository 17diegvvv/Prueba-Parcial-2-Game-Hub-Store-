package com.gamehub.inventory.dto;
import com.gamehub.inventory.model.TipoMovimiento;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovimientoResponseDTO {
    private Long id;
    private TipoMovimiento tipo;
    private Integer cantidad;
    private String motivo;
    private LocalDateTime fecha;
}

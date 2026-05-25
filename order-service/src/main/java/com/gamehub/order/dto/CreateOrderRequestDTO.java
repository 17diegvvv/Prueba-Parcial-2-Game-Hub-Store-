package com.gamehub.order.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CreateOrderRequestDTO {
    @NotNull(message = "userId es obligatorio")
    private Long userId;
    @NotEmpty(message = "La orden debe tener al menos un producto")
    @Valid
    private List<OrderItemDTO> items;
    private String bodega;
}

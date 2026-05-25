package com.gamehub.payment.dto;
import com.gamehub.payment.model.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CreatePaymentRequestDTO {
    @NotNull(message = "orderId es obligatorio")
    private Long orderId;
    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    private BigDecimal monto;
    @NotNull(message = "El método de pago es obligatorio")
    private PaymentMethod metodo;
}

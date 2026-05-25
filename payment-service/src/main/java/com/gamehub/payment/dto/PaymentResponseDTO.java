package com.gamehub.payment.dto;
import com.gamehub.payment.model.PaymentMethod;
import com.gamehub.payment.model.PaymentStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentResponseDTO {
    private Long id;
    private Long orderId;
    private BigDecimal monto;
    private PaymentMethod metodo;
    private PaymentStatus status;
    private String referencia;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

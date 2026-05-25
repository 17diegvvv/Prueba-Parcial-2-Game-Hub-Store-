package com.gamehub.inventory.dto;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @AllArgsConstructor @Builder
public class ErrorResponseDTO {
    private int status;
    private String error;
    private String mensaje;
    private LocalDateTime timestamp;
}

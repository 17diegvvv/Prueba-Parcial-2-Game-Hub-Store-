package com.gamehub.order.exception;

import com.gamehub.order.dto.ErrorResponseDTO;
import feign.FeignException;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNotFound(OrderNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponseDTO.builder().status(404).error("Not Found")
                .mensaje(ex.getMessage()).timestamp(LocalDateTime.now()).build());
    }

    @ExceptionHandler(OrderCancelException.class)
    public ResponseEntity<ErrorResponseDTO> handleCancel(OrderCancelException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponseDTO.builder().status(400).error("Operación inválida")
                .mensaje(ex.getMessage()).timestamp(LocalDateTime.now()).build());
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ErrorResponseDTO> handleStock(StockInsuficienteException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ErrorResponseDTO.builder().status(409).error("Stock insuficiente")
                .mensaje(ex.getMessage()).timestamp(LocalDateTime.now()).build());
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponseDTO> handleFeign(FeignException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(ErrorResponseDTO.builder().status(503).error("Servicio externo no disponible")
                .mensaje("No se pudo comunicar con un microservicio externo")
                .timestamp(LocalDateTime.now()).build());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(MethodArgumentNotValidException ex) {
        String errores = ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage).collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponseDTO.builder().status(400).error("Validación fallida")
                .mensaje(errores).timestamp(LocalDateTime.now()).build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponseDTO.builder().status(500).error("Error interno")
                .mensaje("Contacte al administrador").timestamp(LocalDateTime.now()).build());
    }
}

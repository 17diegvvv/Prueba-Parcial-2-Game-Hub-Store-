package com.gamehub.payment.controller;

import com.gamehub.payment.dto.*;
import com.gamehub.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;

    @GetMapping
    public ResponseEntity<List<PaymentResponseDTO>> getAll() {
        log.info("GET /payments");
        return ResponseEntity.ok(paymentService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> getById(@PathVariable Long id) {
        log.info("GET /payments/{}", id);
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponseDTO> getByOrder(@PathVariable Long orderId) {
        log.info("GET /payments/order/{}", orderId);
        return ResponseEntity.ok(paymentService.getByOrderId(orderId));
    }

    @PostMapping
    public ResponseEntity<PaymentResponseDTO> crear(@Valid @RequestBody CreatePaymentRequestDTO dto) {
        log.info("POST /payments - orden {}", dto.getOrderId());
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.crearPago(dto));
    }

    @PutMapping("/{id}/confirmar")
    public ResponseEntity<PaymentResponseDTO> confirmar(@PathVariable Long id) {
        log.info("PUT /payments/{}/confirmar", id);
        return ResponseEntity.ok(paymentService.confirmarPago(id));
    }

    @PutMapping("/{id}/rechazar")
    public ResponseEntity<PaymentResponseDTO> rechazar(@PathVariable Long id) {
        log.info("PUT /payments/{}/rechazar", id);
        return ResponseEntity.ok(paymentService.rechazarPago(id));
    }
}

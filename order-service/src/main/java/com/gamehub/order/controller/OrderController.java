package com.gamehub.order.controller;

import com.gamehub.order.dto.*;
import com.gamehub.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAll() {
        log.info("GET /orders");
        return ResponseEntity.ok(orderService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getById(@PathVariable Long id) {
        log.info("GET /orders/{}", id);
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponseDTO>> getByUser(@PathVariable Long userId) {
        log.info("GET /orders/user/{}", userId);
        return ResponseEntity.ok(orderService.getByUser(userId));
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> crear(@Valid @RequestBody CreateOrderRequestDTO dto) {
        log.info("POST /orders - usuario {}", dto.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.crearOrden(dto));
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<OrderResponseDTO> cancelar(@PathVariable Long id) {
        log.info("PUT /orders/{}/cancelar", id);
        return ResponseEntity.ok(orderService.cancelarOrden(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> actualizarStatus(@PathVariable Long id,
                                                  @RequestParam String status) {
        log.info("PUT /orders/{}/status -> {}", id, status);
        if ("PAGADO".equals(status)) orderService.marcarComoPagado(id);
        return ResponseEntity.ok().build();
    }
}

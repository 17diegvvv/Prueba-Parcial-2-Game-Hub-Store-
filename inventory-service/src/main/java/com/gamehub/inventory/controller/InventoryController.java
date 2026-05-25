package com.gamehub.inventory.controller;

import com.gamehub.inventory.dto.*;
import com.gamehub.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);
    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<InventoryResponseDTO>> getAll() {
        log.info("GET /inventory");
        return ResponseEntity.ok(inventoryService.getAll());
    }

    @GetMapping("/{productId}")
    public ResponseEntity<List<InventoryResponseDTO>> getByProduct(@PathVariable Long productId) {
        log.info("GET /inventory/{}", productId);
        return ResponseEntity.ok(inventoryService.getByProductId(productId));
    }

    @GetMapping("/bajo-stock")
    public ResponseEntity<List<InventoryResponseDTO>> getBajoStock() {
        log.info("GET /inventory/bajo-stock");
        return ResponseEntity.ok(inventoryService.getBajoStock());
    }

    @GetMapping("/historial/{inventoryId}")
    public ResponseEntity<List<MovimientoResponseDTO>> getHistorial(@PathVariable Long inventoryId) {
        log.info("GET /inventory/historial/{}", inventoryId);
        return ResponseEntity.ok(inventoryService.getHistorial(inventoryId));
    }

    @PostMapping("/entrada")
    public ResponseEntity<InventoryResponseDTO> registrarEntrada(@Valid @RequestBody MovimientoRequestDTO dto) {
        log.info("POST /inventory/entrada - producto {}", dto.getProductId());
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.registrarEntrada(dto));
    }

    @PostMapping("/salida")
    public ResponseEntity<InventoryResponseDTO> registrarSalida(@Valid @RequestBody MovimientoRequestDTO dto) {
        log.info("POST /inventory/salida - producto {}", dto.getProductId());
        return ResponseEntity.ok(inventoryService.registrarSalida(dto));
    }
}

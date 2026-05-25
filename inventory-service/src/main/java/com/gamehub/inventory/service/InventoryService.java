package com.gamehub.inventory.service;

import com.gamehub.inventory.dto.*;
import com.gamehub.inventory.exception.*;
import com.gamehub.inventory.model.*;
import com.gamehub.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private final InventoryRepository inventoryRepo;
    private final InventoryMovementRepository movementRepo;

    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getAll() {
        log.info("Consultando inventario completo");
        return inventoryRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getByProductId(Long productId) {
        log.info("Consultando stock del producto {}", productId);
        List<Inventory> list = inventoryRepo.findByProductId(productId);
        if (list.isEmpty()) throw new InventoryNotFoundException(productId);
        return list.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public InventoryResponseDTO registrarEntrada(MovimientoRequestDTO dto) {
        log.info("ENTRADA: {} unidades - producto {} bodega {}", dto.getCantidad(), dto.getProductId(), dto.getBodega());
        Inventory inv = inventoryRepo.findByProductIdAndBodega(dto.getProductId(), dto.getBodega())
            .orElseGet(() -> Inventory.builder()
                .productId(dto.getProductId()).bodega(dto.getBodega())
                .stockActual(0).stockMinimo(5).build());
        inv.setStockActual(inv.getStockActual() + dto.getCantidad());
        inv = inventoryRepo.save(inv);
        registrarMovimiento(inv, TipoMovimiento.ENTRADA, dto.getCantidad(), dto.getMotivo());
        log.info("Stock actualizado producto {} -> {}", inv.getProductId(), inv.getStockActual());
        return toDTO(inv);
    }

    @Transactional
    public InventoryResponseDTO registrarSalida(MovimientoRequestDTO dto) {
        log.info("SALIDA: {} unidades - producto {} bodega {}", dto.getCantidad(), dto.getProductId(), dto.getBodega());
        Inventory inv = inventoryRepo.findByProductIdAndBodega(dto.getProductId(), dto.getBodega())
            .orElseThrow(() -> new InventoryNotFoundException(dto.getProductId(), dto.getBodega()));
        if (inv.getStockActual() < dto.getCantidad()) {
            log.warn("Stock insuficiente producto {}. Disponible: {}, Solicitado: {}",
                dto.getProductId(), inv.getStockActual(), dto.getCantidad());
            throw new StockInsuficienteException(inv.getStockActual(), dto.getCantidad());
        }
        inv.setStockActual(inv.getStockActual() - dto.getCantidad());
        inv = inventoryRepo.save(inv);
        registrarMovimiento(inv, TipoMovimiento.SALIDA, dto.getCantidad(), dto.getMotivo());
        log.info("Salida registrada. Stock restante producto {}: {}", inv.getProductId(), inv.getStockActual());
        return toDTO(inv);
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> getHistorial(Long inventoryId) {
        log.info("Historial del inventario {}", inventoryId);
        return movementRepo.findByInventoryIdOrderByFechaDesc(inventoryId).stream()
            .map(m -> MovimientoResponseDTO.builder()
                .id(m.getId()).tipo(m.getTipo()).cantidad(m.getCantidad())
                .motivo(m.getMotivo()).fecha(m.getFecha()).build())
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getBajoStock() {
        log.info("Consultando bajo stock");
        return inventoryRepo.findAllBajoStock().stream().map(this::toDTO).collect(Collectors.toList());
    }

    private void registrarMovimiento(Inventory inv, TipoMovimiento tipo, Integer cantidad, String motivo) {
        movementRepo.save(InventoryMovement.builder()
            .inventory(inv).tipo(tipo).cantidad(cantidad).motivo(motivo).build());
    }

    private InventoryResponseDTO toDTO(Inventory inv) {
        return InventoryResponseDTO.builder()
            .id(inv.getId()).productId(inv.getProductId()).bodega(inv.getBodega())
            .stockActual(inv.getStockActual()).stockMinimo(inv.getStockMinimo())
            .bajoStock(inv.getStockActual() <= inv.getStockMinimo())
            .updatedAt(inv.getUpdatedAt()).build();
    }
}

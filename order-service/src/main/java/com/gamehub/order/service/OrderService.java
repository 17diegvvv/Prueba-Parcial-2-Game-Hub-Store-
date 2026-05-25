package com.gamehub.order.service;

import com.gamehub.order.client.InventoryClient;
import com.gamehub.order.dto.*;
import com.gamehub.order.exception.*;
import com.gamehub.order.model.*;
import com.gamehub.order.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepo;
    private final InventoryClient inventoryClient;

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAll() {
        log.info("Consultando todas las órdenes");
        return orderRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getById(Long id) {
        log.info("Consultando orden {}", id);
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getByUser(Long userId) {
        log.info("Órdenes del usuario {}", userId);
        return orderRepo.findByUserId(userId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public OrderResponseDTO crearOrden(CreateOrderRequestDTO req) {
        log.info("Creando orden para usuario {}. Items: {}", req.getUserId(), req.getItems().size());
        String bodega = req.getBodega() != null ? req.getBodega() : "Bodega Central";

        // Verificar stock para cada producto antes de crear la orden
        for (OrderItemDTO item : req.getItems()) {
            List<InventoryDTO> stocks = inventoryClient.getStockByProduct(item.getProductId());
            int stockDisponible = stocks.stream()
                .filter(s -> s.getBodega().equals(bodega))
                .mapToInt(InventoryDTO::getStockActual).sum();
            if (stockDisponible < item.getCantidad()) {
                log.warn("Stock insuficiente para producto {}. Disponible: {}, Solicitado: {}",
                    item.getProductId(), stockDisponible, item.getCantidad());
                throw new StockInsuficienteException(item.getProductId());
            }
        }

        // Crear la orden
        Order order = Order.builder()
            .userId(req.getUserId())
            .status(OrderStatus.PENDIENTE)
            .total(BigDecimal.ZERO)
            .build();
        order = orderRepo.save(order);

        // Crear detalles y calcular total
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemDTO item : req.getItems()) {
            BigDecimal subtotal = item.getPrecioUnitario()
                .multiply(BigDecimal.valueOf(item.getCantidad()));
            OrderDetail detail = OrderDetail.builder()
                .order(order)
                .productId(item.getProductId())
                .cantidad(item.getCantidad())
                .precioUnitario(item.getPrecioUnitario())
                .subtotal(subtotal)
                .build();
            order.getDetails().add(detail);
            total = total.add(subtotal);

            // Descontar stock en inventory-service
            inventoryClient.descontarStock(new StockSalidaRequestDTO(
                item.getProductId(), bodega, item.getCantidad(),
                "Orden #" + order.getId()));
        }

        order.setTotal(total);
        order = orderRepo.save(order);
        log.info("Orden {} creada. Total: {}", order.getId(), order.getTotal());
        return toDTO(order);
    }

    @Transactional
    public OrderResponseDTO cancelarOrden(Long id) {
        log.info("Cancelando orden {}", id);
        Order order = findOrThrow(id);
        if (order.getStatus() != OrderStatus.PENDIENTE) {
            throw new OrderCancelException(
                "Solo se pueden cancelar órdenes en estado PENDIENTE. Estado actual: " + order.getStatus());
        }
        order.setStatus(OrderStatus.CANCELADO);
        log.info("Orden {} cancelada", id);
        return toDTO(orderRepo.save(order));
    }

    @Transactional
    public void marcarComoPagado(Long id) {
        log.info("Marcando orden {} como PAGADO", id);
        Order order = findOrThrow(id);
        order.setStatus(OrderStatus.PAGADO);
        orderRepo.save(order);
    }

    private Order findOrThrow(Long id) {
        return orderRepo.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    private OrderResponseDTO toDTO(Order o) {
        List<OrderDetailResponseDTO> details = o.getDetails().stream()
            .map(d -> OrderDetailResponseDTO.builder()
                .id(d.getId()).productId(d.getProductId())
                .cantidad(d.getCantidad()).precioUnitario(d.getPrecioUnitario())
                .subtotal(d.getSubtotal()).build())
            .collect(Collectors.toList());
        return OrderResponseDTO.builder()
            .id(o.getId()).userId(o.getUserId()).status(o.getStatus())
            .total(o.getTotal()).createdAt(o.getCreatedAt()).details(details).build();
    }
}

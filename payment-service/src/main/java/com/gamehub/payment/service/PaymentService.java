package com.gamehub.payment.service;

import com.gamehub.payment.client.OrderClient;
import com.gamehub.payment.dto.*;
import com.gamehub.payment.exception.*;
import com.gamehub.payment.model.*;
import com.gamehub.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository paymentRepo;
    private final OrderClient orderClient;

    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getAll() {
        log.info("Consultando todos los pagos");
        return paymentRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PaymentResponseDTO getById(Long id) {
        log.info("Consultando pago {}", id);
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PaymentResponseDTO getByOrderId(Long orderId) {
        log.info("Consultando pago de orden {}", orderId);
        return toDTO(paymentRepo.findByOrderId(orderId)
            .orElseThrow(() -> new PaymentNotFoundException(orderId)));
    }

    @Transactional
    public PaymentResponseDTO crearPago(CreatePaymentRequestDTO req) {
        log.info("Creando pago para orden {} - monto {} - método {}",
            req.getOrderId(), req.getMonto(), req.getMetodo());

        // Regla de negocio: una orden solo puede tener un pago
        if (paymentRepo.existsByOrderId(req.getOrderId())) {
            log.warn("Intento de duplicar pago para orden {}", req.getOrderId());
            throw new PaymentAlreadyExistsException(req.getOrderId());
        }

        Payment payment = Payment.builder()
            .orderId(req.getOrderId())
            .monto(req.getMonto())
            .metodo(req.getMetodo())
            .status(PaymentStatus.PENDIENTE)
            .referencia(UUID.randomUUID().toString())
            .build();

        payment = paymentRepo.save(payment);
        log.info("Pago {} creado con referencia {}", payment.getId(), payment.getReferencia());
        return toDTO(payment);
    }

    @Transactional
    public PaymentResponseDTO confirmarPago(Long id) {
        log.info("Confirmando pago {}", id);
        Payment payment = findOrThrow(id);

        if (payment.getStatus() != PaymentStatus.PENDIENTE) {
            throw new InvalidPaymentStateException(
                "Solo se pueden confirmar pagos PENDIENTES. Estado actual: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.APROBADO);
        payment = paymentRepo.save(payment);

        // Notificar al order-service que la orden está pagada
        try {
            orderClient.actualizarEstadoOrden(payment.getOrderId(), "PAGADO");
            log.info("Orden {} marcada como PAGADO en order-service", payment.getOrderId());
        } catch (Exception e) {
            log.error("No se pudo notificar a order-service para orden {}: {}",
                payment.getOrderId(), e.getMessage());
        }

        log.info("Pago {} APROBADO. Referencia: {}", payment.getId(), payment.getReferencia());
        return toDTO(payment);
    }

    @Transactional
    public PaymentResponseDTO rechazarPago(Long id) {
        log.info("Rechazando pago {}", id);
        Payment payment = findOrThrow(id);

        if (payment.getStatus() != PaymentStatus.PENDIENTE) {
            throw new InvalidPaymentStateException(
                "Solo se pueden rechazar pagos PENDIENTES. Estado actual: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.RECHAZADO);
        payment = paymentRepo.save(payment);
        log.info("Pago {} RECHAZADO. Referencia: {}", payment.getId(), payment.getReferencia());
        return toDTO(payment);
    }

    private Payment findOrThrow(Long id) {
        return paymentRepo.findById(id)
            .orElseThrow(() -> new PaymentNotFoundException(id));
    }

    private PaymentResponseDTO toDTO(Payment p) {
        return PaymentResponseDTO.builder()
            .id(p.getId()).orderId(p.getOrderId()).monto(p.getMonto())
            .metodo(p.getMetodo()).status(p.getStatus()).referencia(p.getReferencia())
            .createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt()).build();
    }
}

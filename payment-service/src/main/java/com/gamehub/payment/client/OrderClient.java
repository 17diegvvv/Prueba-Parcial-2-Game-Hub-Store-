package com.gamehub.payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "order-service", url = "${order.service.url}")
public interface OrderClient {
    @PutMapping("/orders/{id}/status")
    void actualizarEstadoOrden(@PathVariable Long id, @RequestParam String status);
}

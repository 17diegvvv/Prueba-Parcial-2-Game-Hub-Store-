package com.gamehub.order.client;

import com.gamehub.order.dto.InventoryDTO;
import com.gamehub.order.dto.StockSalidaRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name = "inventory-service", url = "${inventory.service.url}")
public interface InventoryClient {

    @GetMapping("/inventory/{productId}")
    List<InventoryDTO> getStockByProduct(@PathVariable Long productId);

    @PostMapping("/inventory/salida")
    InventoryDTO descontarStock(@RequestBody StockSalidaRequestDTO req);
}

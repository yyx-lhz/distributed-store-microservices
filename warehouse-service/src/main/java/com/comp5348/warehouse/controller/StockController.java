package com.comp5348.warehouse.controller;

import com.comp5348.warehouse.dto.AddProductRequest;
import com.comp5348.warehouse.dto.InventoryResponse;
import com.comp5348.warehouse.dto.StockReservationRequest;
import com.comp5348.warehouse.dto.StockReservationResponse;
import com.comp5348.warehouse.entity.Inventory;
import com.comp5348.warehouse.service.InventoryService;
import com.comp5348.warehouse.service.ReservationHandler;
import com.comp5348.warehouse.service.StockManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
@Slf4j
public class StockController {

    private final StockManager stockManager;
    private final ReservationHandler reservationHandler;
    private final InventoryService inventoryService;

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkStockAvailability(
            @RequestParam String productId,
            @RequestParam Integer quantity) {
        log.info("REST: Check stock availability for product: {}, quantity: {}", productId, quantity);

        boolean available = stockManager.checkStockAvailability(productId, quantity);
        return ResponseEntity.ok(available);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getStockByProduct(@PathVariable String productId) {
        log.info("REST: Get stock for product: {}", productId);

        InventoryResponse response = stockManager.getStockByProduct(productId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllStock() {
        log.info("REST: Get all stock");

        List<InventoryResponse> responses = stockManager.getAllStock();
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/reserve")
    public ResponseEntity<StockReservationResponse> reserveStock(
            @RequestBody StockReservationRequest request) {
        log.info("REST: Reserve stock for order: {}", request.getOrderId());

        StockReservationResponse response = reservationHandler.reserveItems(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/release")
    public ResponseEntity<String> releaseStock(
            @RequestParam String orderId,
            @RequestParam String warehouseId) {
        log.info("REST: Release stock for order: {}", orderId);

        reservationHandler.releaseReservation(orderId, warehouseId);
        return ResponseEntity.ok("Stock released successfully");
    }

    @PostMapping("/add")
    public ResponseEntity<InventoryResponse> addProduct(@RequestBody AddProductRequest request) {
        log.info("REST: Add product {} with quantity {}", request.getProductId(), request.getQuantity());

        Inventory inventory = inventoryService.addProduct(request.getProductId(), request.getQuantity());

        InventoryResponse response = new InventoryResponse(
                inventory.getProductId(),
                stockManager.getCurrentWarehouseId(),
                inventory.getQuantity(),
                inventory.getReserved(),
                inventory.getAvailableQuantity()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

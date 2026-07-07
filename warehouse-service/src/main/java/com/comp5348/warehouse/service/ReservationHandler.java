package com.comp5348.warehouse.service;

import com.comp5348.warehouse.dto.StockReservationRequest;
import com.comp5348.warehouse.dto.StockReservationResponse;
import com.comp5348.warehouse.entity.Inventory;
import com.comp5348.warehouse.entity.Warehouse;
import com.comp5348.warehouse.repository.InventoryRepository;
import com.comp5348.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationHandler {

    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;

    // Track order reservations for rollback purposes
    private final Map<String, Map<String, Integer>> orderReservations = new HashMap<>();

    @Transactional
    public StockReservationResponse reserveItems(StockReservationRequest request) {
        log.info("Processing reservation request for order: {}, warehouse: {}",
                request.getOrderId(), request.getWarehouseId());

        try {
            Warehouse warehouse = warehouseRepository.findByWarehouseId(request.getWarehouseId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Warehouse not found: " + request.getWarehouseId()));

            Map<String, Integer> reservedItems = new HashMap<>();

            // Reserve all items
            for (StockReservationRequest.StockItem item : request.getItems()) {
                Inventory inventory = inventoryRepository.findByWarehouseIdAndProductId(
                        warehouse.getId(), item.getProductId())
                        .orElseThrow(() -> new IllegalStateException(
                                "Product not found: " + item.getProductId()));

                if (!inventory.canReserve(item.getQuantity())) {
                    // Rollback already reserved items
                    rollbackReservation(warehouse.getId(), reservedItems);
                    return createFailureResponse(request.getOrderId(), request.getWarehouseId(),
                            "Insufficient stock for product: " + item.getProductId());
                }

                inventory.reserve(item.getQuantity());
                inventoryRepository.save(inventory);
                reservedItems.put(item.getProductId(), item.getQuantity());

                log.info("Reserved {} units of product {} for order {}",
                        item.getQuantity(), item.getProductId(), request.getOrderId());
            }

            // Track reservation for potential rollback
            orderReservations.put(request.getOrderId(), reservedItems);

            log.info("Successfully reserved all items for order: {}", request.getOrderId());

            return new StockReservationResponse(
                    request.getOrderId(),
                    request.getWarehouseId(),
                    "reserved",
                    "All items reserved successfully",
                    LocalDateTime.now()
            );

        } catch (Exception e) {
            log.error("Error processing reservation for order: {}", request.getOrderId(), e);
            return createFailureResponse(request.getOrderId(), request.getWarehouseId(),
                    "Reservation failed: " + e.getMessage());
        }
    }

    @Transactional
    public void releaseReservation(String orderId, String warehouseId) {
        log.info("Releasing reservation for order: {} from warehouse: {}", orderId, warehouseId);

        Map<String, Integer> reservedItems = orderReservations.get(orderId);
        if (reservedItems == null || reservedItems.isEmpty()) {
            log.warn("No reservation found for order: {}", orderId);
            return;
        }

        try {
            Warehouse warehouse = warehouseRepository.findByWarehouseId(warehouseId)
                    .orElseThrow(() -> new IllegalStateException("Warehouse not found: " + warehouseId));

            rollbackReservation(warehouse.getId(), reservedItems);
            orderReservations.remove(orderId);

            log.info("Successfully released reservation for order: {}", orderId);

        } catch (Exception e) {
            log.error("Error releasing reservation for order: {}", orderId, e);
        }
    }

    @Transactional
    public void commitReservation(String orderId, String warehouseId) {
        log.info("Committing reservation for order: {} from warehouse: {}", orderId, warehouseId);

        Map<String, Integer> reservedItems = orderReservations.get(orderId);
        if (reservedItems == null || reservedItems.isEmpty()) {
            log.warn("No reservation found for order: {}", orderId);
            return;
        }

        try {
            Warehouse warehouse = warehouseRepository.findByWarehouseId(warehouseId)
                    .orElseThrow(() -> new IllegalStateException("Warehouse not found: " + warehouseId));

            // Commit reservation: reduce both quantity and reserved
            for (Map.Entry<String, Integer> entry : reservedItems.entrySet()) {
                try {
                    Inventory inventory = inventoryRepository.findByWarehouseIdAndProductId(
                            warehouse.getId(), entry.getKey())
                            .orElseThrow(() -> new IllegalStateException("Product not found: " + entry.getKey()));

                    inventory.commitReservation(entry.getValue());
                    inventoryRepository.save(inventory);
                    log.info("Committed {} units of product {} for order {}",
                            entry.getValue(), entry.getKey(), orderId);
                } catch (Exception e) {
                    log.error("Error committing reservation for product: {}", entry.getKey(), e);
                    throw e;
                }
            }

            // Remove from tracking after successful commit
            orderReservations.remove(orderId);
            log.info("Successfully committed reservation for order: {}", orderId);

        } catch (Exception e) {
            log.error("Error committing reservation for order: {}", orderId, e);
        }
    }

    private void rollbackReservation(Long warehouseId, Map<String, Integer> reservedItems) {
        for (Map.Entry<String, Integer> entry : reservedItems.entrySet()) {
            try {
                Inventory inventory = inventoryRepository.findByWarehouseIdAndProductId(
                        warehouseId, entry.getKey())
                        .orElse(null);

                if (inventory != null) {
                    inventory.release(entry.getValue());
                    inventoryRepository.save(inventory);
                    log.info("Released {} units of product {}", entry.getValue(), entry.getKey());
                }
            } catch (Exception e) {
                log.error("Error rolling back reservation for product: {}", entry.getKey(), e);
            }
        }
    }

    private StockReservationResponse createFailureResponse(String orderId, String warehouseId, String message) {
        return new StockReservationResponse(
                orderId,
                warehouseId,
                "failed",
                message,
                LocalDateTime.now()
        );
    }
}

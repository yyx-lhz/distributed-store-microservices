package com.comp5348.warehouse.service;

import com.comp5348.warehouse.dto.InventoryResponse;
import com.comp5348.warehouse.entity.Inventory;
import com.comp5348.warehouse.entity.Warehouse;
import com.comp5348.warehouse.repository.InventoryRepository;
import com.comp5348.warehouse.repository.WarehouseRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockManager {

    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;

    @Getter
    @Value("${warehouse.id:W01}")
    private String currentWarehouseId;

    @Transactional(readOnly = true)
    public boolean checkStockAvailability(String productId, Integer quantity) {
        log.info("Checking stock availability for product: {}, quantity: {}", productId, quantity);

        Warehouse warehouse = warehouseRepository.findByWarehouseId(currentWarehouseId)
                .orElseThrow(() -> new IllegalStateException("Warehouse not found: " + currentWarehouseId));

        Optional<Inventory> inventoryOpt = inventoryRepository.findByWarehouseIdAndProductIdReadOnly(
                warehouse.getId(), productId);

        if (inventoryOpt.isEmpty()) {
            log.warn("Product not found in warehouse: {}", productId);
            return false;
        }

        Inventory inventory = inventoryOpt.get();
        boolean available = inventory.canReserve(quantity);

        log.info("Stock availability for product {}: {} (available: {}, required: {})",
                productId, available, inventory.getAvailableQuantity(), quantity);

        return available;
    }

    @Transactional(readOnly = true)
    public InventoryResponse getStockByProduct(String productId) {
        log.info("Getting stock for product: {}", productId);

        Warehouse warehouse = warehouseRepository.findByWarehouseId(currentWarehouseId)
                .orElseThrow(() -> new IllegalStateException("Warehouse not found: " + currentWarehouseId));

        Inventory inventory = inventoryRepository.findByWarehouseIdAndProductIdReadOnly(
                warehouse.getId(), productId)
                .orElseThrow(() -> new IllegalStateException("Product not found: " + productId));

        return new InventoryResponse(
                inventory.getProductId(),
                currentWarehouseId,
                inventory.getQuantity(),
                inventory.getReserved(),
                inventory.getAvailableQuantity()
        );
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllStock() {
        log.info("Getting all stock for warehouse: {}", currentWarehouseId);

        Warehouse warehouse = warehouseRepository.findByWarehouseId(currentWarehouseId)
                .orElseThrow(() -> new IllegalStateException("Warehouse not found: " + currentWarehouseId));

        List<Inventory> inventories = inventoryRepository.findByWarehouseId(warehouse.getId());

        return inventories.stream()
                .map(inv -> new InventoryResponse(
                        inv.getProductId(),
                        currentWarehouseId,
                        inv.getQuantity(),
                        inv.getReserved(),
                        inv.getAvailableQuantity()
                ))
                .collect(Collectors.toList());
    }

}

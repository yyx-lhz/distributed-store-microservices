package com.comp5348.warehouse.service;

import com.comp5348.warehouse.entity.Inventory;
import com.comp5348.warehouse.entity.Warehouse;
import com.comp5348.warehouse.repository.InventoryRepository;
import com.comp5348.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;

    @Value("${warehouse.id:W01}")
    private String currentWarehouseId;

    @Transactional
    public Inventory addProduct(String productId, Integer quantity) {
        log.info("Adding product {} with quantity {} to warehouse {}",
                productId, quantity, currentWarehouseId);

        Warehouse warehouse = warehouseRepository.findByWarehouseId(currentWarehouseId)
                .orElseThrow(() -> new IllegalStateException("Warehouse not found: " + currentWarehouseId));

        // Check if product already exists
        Inventory inventory = inventoryRepository
                .findByWarehouseIdAndProductId(warehouse.getId(), productId)
                .orElse(null);

        if (inventory != null) {
            // Update existing inventory
            inventory.setQuantity(inventory.getQuantity() + quantity);
            log.info("Updated existing product {} - new quantity: {}", productId, inventory.getQuantity());
        } else {
            // Create new inventory
            inventory = new Inventory();
            inventory.setWarehouseId(warehouse.getId());
            inventory.setProductId(productId);
            inventory.setQuantity(quantity);
            inventory.setReserved(0);
            log.info("Created new product {} with quantity: {}", productId, quantity);
        }

        return inventoryRepository.save(inventory);
    }
}

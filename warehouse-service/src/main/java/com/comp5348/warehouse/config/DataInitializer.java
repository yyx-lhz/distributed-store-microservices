package com.comp5348.warehouse.config;

import com.comp5348.warehouse.entity.Inventory;
import com.comp5348.warehouse.entity.Warehouse;
import com.comp5348.warehouse.repository.InventoryRepository;
import com.comp5348.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;

    @Value("${warehouse.id:W01}")
    private String warehouseId;

    @Override
    public void run(String... args) {
        log.info("Initializing warehouse data for warehouse: {}", warehouseId);

        // Check if warehouse already exists
        if (warehouseRepository.findByWarehouseId(warehouseId).isPresent()) {
            log.info("Warehouse {} already exists, skipping initialization", warehouseId);
            return;
        }

        // Create warehouse
        Warehouse warehouse = new Warehouse();
        warehouse.setWarehouseId(warehouseId);
        warehouse.setName("Warehouse " + warehouseId);
        warehouse.setLocation(getWarehouseLocation(warehouseId));
        warehouse = warehouseRepository.save(warehouse);
        log.info("Created warehouse: {}", warehouse.getWarehouseId());

        Random random = new Random(); // Instantiate Random object

        // Create initial inventory
        createInventory(warehouse.getId(), "P006", random.nextInt(26));
        createInventory(warehouse.getId(), "P007", random.nextInt(26));
        createInventory(warehouse.getId(), "P008", random.nextInt(26));
        createInventory(warehouse.getId(), "P009", random.nextInt(26));
        createInventory(warehouse.getId(), "P010", random.nextInt(26));
        createInventory(warehouse.getId(), "P011", random.nextInt(26));
        createInventory(warehouse.getId(), "P012", random.nextInt(26));
        createInventory(warehouse.getId(), "P013", random.nextInt(26));
        createInventory(warehouse.getId(), "P014", random.nextInt(26));
        createInventory(warehouse.getId(), "P015", random.nextInt(26));

        log.info("Warehouse initialization complete for {}", warehouseId);
    }

    private void createInventory(Long warehouseId, String productId, Integer quantity) {
        Inventory inventory = new Inventory();
        inventory.setWarehouseId(warehouseId);
        inventory.setProductId(productId);
        inventory.setQuantity(quantity);
        inventory.setReserved(0);
        inventoryRepository.save(inventory);
        log.info("Created inventory for product {} with quantity {}", productId, quantity);
    }

    private String getWarehouseLocation(String warehouseId) {
        return switch (warehouseId) {
            case "W01" -> "Sydney, NSW";
            case "W02" -> "Melbourne, VIC";
            default -> "Unknown Location";
        };
    }
}

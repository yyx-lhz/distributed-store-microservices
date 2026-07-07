package com.comp5348.warehouse.repository;

import com.comp5348.warehouse.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findByWarehouseIdAndProductId(Long warehouseId, String productId);

    // Read-only variant without lock for queries that don't modify data
    @Query("SELECT i FROM Inventory i WHERE i.warehouseId = :warehouseId AND i.productId = :productId")
    Optional<Inventory> findByWarehouseIdAndProductIdReadOnly(@Param("warehouseId") Long warehouseId,
                                                               @Param("productId") String productId);

    List<Inventory> findByWarehouseId(Long warehouseId);

    List<Inventory> findByProductId(String productId);
}

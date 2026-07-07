package com.comp5348.warehouse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"warehouse_id", "product_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer reserved = 0;

    @UpdateTimestamp
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    public Integer getAvailableQuantity() {
        return quantity - reserved;
    }

    public boolean canReserve(Integer requestedQuantity) {
        return getAvailableQuantity() >= requestedQuantity;
    }

    public void reserve(Integer requestedQuantity) {
        if (!canReserve(requestedQuantity)) {
            throw new IllegalStateException("Insufficient stock available");
        }
        this.reserved += requestedQuantity;
    }

    public void release(Integer requestedQuantity) {
        if (this.reserved < requestedQuantity) {
            throw new IllegalStateException("Cannot release more than reserved");
        }
        this.reserved -= requestedQuantity;
    }

    public void commitReservation(Integer requestedQuantity) {
        if (this.reserved < requestedQuantity) {
            throw new IllegalStateException("Cannot commit more than reserved");
        }
        this.quantity -= requestedQuantity;
        this.reserved -= requestedQuantity;
    }
}

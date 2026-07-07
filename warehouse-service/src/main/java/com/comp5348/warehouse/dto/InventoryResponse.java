package com.comp5348.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {
    private String productId;
    private String warehouseId;
    private Integer totalQuantity;
    private Integer reservedQuantity;
    private Integer availableQuantity;
}

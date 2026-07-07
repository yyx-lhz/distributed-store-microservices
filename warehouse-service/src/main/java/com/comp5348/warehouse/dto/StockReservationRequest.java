package com.comp5348.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockReservationRequest {
    private String orderId;
    private String warehouseId;
    private List<StockItem> items;
    private LocalDateTime timestamp;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StockItem {
        private String productId;
        private Integer quantity;
    }
}

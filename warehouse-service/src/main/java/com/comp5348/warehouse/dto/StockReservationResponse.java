package com.comp5348.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockReservationResponse {
    private String orderId;
    private String warehouseId;
    private String status;
    private String details;
    private LocalDateTime timestamp;
}

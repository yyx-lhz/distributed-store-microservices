package com.comp5348.app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductWithStockResponse {
    private Long id;
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private String brand;
    private String image;
    private Integer availableStock;
    private LocalDateTime createdAt;
}

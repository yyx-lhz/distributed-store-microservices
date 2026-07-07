package com.comp5348.app.controller;

import com.comp5348.app.dto.ProductWithStockResponse;
import com.comp5348.app.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Catalog", description = "APIs for browsing product catalog with real-time stock availability")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "Get all products with stock", description = "Retrieves the complete product catalog with available stock from all warehouses")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully with stock information")
    })
    @GetMapping
    public ResponseEntity<List<ProductWithStockResponse>> getAllProducts() {
        log.info("Get all products with stock request received");
        List<ProductWithStockResponse> products = productService.getAllProductsWithStock();
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Get product by ID with stock", description = "Retrieves detailed information about a specific product with available stock from all warehouses")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product found and returned with stock information"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @GetMapping("/{productId}")
    public ResponseEntity<ProductWithStockResponse> getProduct(
            @Parameter(description = "Product ID to retrieve") @PathVariable String productId) {
        log.info("Get product with stock request received for productId: {}", productId);
        ProductWithStockResponse product = productService.getProductWithStock(productId);
        return ResponseEntity.ok(product);
    }
}

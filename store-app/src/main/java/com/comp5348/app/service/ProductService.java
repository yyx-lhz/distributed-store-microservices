package com.comp5348.app.service;

import com.comp5348.app.dto.ProductWithStockResponse;
import com.comp5348.app.entity.Product;
import com.comp5348.app.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final RestTemplateBuilder restTemplateBuilder;

    // Warehouse service URLs - can be moved to configuration
    private static final List<String> WAREHOUSE_URLS = List.of(
            "http://localhost:8091/warehouse-service",
            "http://localhost:8092/warehouse-service"
    );

    private static final int TIMEOUT_SECONDS = 5;

    public List<ProductWithStockResponse> getAllProductsWithStock() {
        log.info("Fetching all products with stock information");
        List<Product> products = productRepository.findAll();

        return products.stream()
                .map(this::mapToProductWithStock)
                .collect(Collectors.toList());
    }

    public ProductWithStockResponse getProductWithStock(String productId) {
        log.info("Fetching product with stock for productId: {}", productId);
        Product product = productRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        return mapToProductWithStock(product);
    }

    private ProductWithStockResponse mapToProductWithStock(Product product) {
        Integer totalAvailableStock = getAvailableStockFromWarehouses(product.getProductId());

        ProductWithStockResponse response = new ProductWithStockResponse();
        response.setId(product.getId());
        response.setProductId(product.getProductId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setBrand(product.getBrand());
        response.setImage(product.getImage());
        response.setAvailableStock(totalAvailableStock);
        response.setCreatedAt(product.getCreatedAt());

        return response;
    }

    /**
     * Create a RestTemplate with specific timeout settings for warehouse calls
     */
    private RestTemplate createRestTemplateWithTimeout() {
        return restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                .setReadTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                .build();
    }

    /**
     * Query all warehouses in parallel with 5-second timeout
     */
    private Integer getAvailableStockFromWarehouses(String productId) {
        log.info("Querying {} warehouses in parallel for product: {}", WAREHOUSE_URLS.size(), productId);

        RestTemplate timeoutRestTemplate = createRestTemplateWithTimeout();

        // Create a CompletableFuture for each warehouse query
        List<CompletableFuture<Integer>> futures = WAREHOUSE_URLS.stream()
                .map(warehouseUrl -> CompletableFuture.supplyAsync(() ->
                    queryWarehouseStock(timeoutRestTemplate, warehouseUrl, productId)
                ))
                .toList();

        // Wait for all futures to complete with overall timeout
        try {
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0])
            );

            // Apply timeout to the entire operation
            allFutures.orTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS).join();

        } catch (Exception e) {
            log.warn("Some warehouse queries timed out or failed: {}", e.getMessage());
        }

        // Collect results from all completed futures
        int totalStock = futures.stream()
                .map(future -> {
                    try {
                        return future.getNow(0); // Get result if available, otherwise 0
                    } catch (Exception e) {
                        return 0;
                    }
                })
                .mapToInt(Integer::intValue)
                .sum();

        log.info("Total available stock for product {} from {} warehouses: {}",
                productId, WAREHOUSE_URLS.size(), totalStock);
        return totalStock;
    }

    /**
     * Query a single warehouse for stock availability
     */
    private Integer queryWarehouseStock(RestTemplate restTemplate, String warehouseUrl, String productId) {
        try {
            String url = warehouseUrl + "/api/stock/" + productId;
            log.debug("Querying warehouse at: {}", url);

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response != null && response.containsKey("availableQuantity")) {
                Integer available = (Integer) response.get("availableQuantity");
                if (available != null && available > 0) {
                    log.debug("Warehouse {} has {} available for product {}",
                            warehouseUrl, available, productId);
                    return available;
                }
            }
            return 0;
        } catch (Exception e) {
            log.warn("Failed to get stock from warehouse {}: {}", warehouseUrl, e.getMessage());
            return 0;
        }
    }
}

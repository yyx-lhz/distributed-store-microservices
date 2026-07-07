package com.comp5348.app.controller;

import com.comp5348.app.dto.OrderRequest;
import com.comp5348.app.dto.OrderResponse;
import com.comp5348.app.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Order Management", description = "APIs for managing customer orders")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Place a new order", description = "Creates a new order with stock reservation, payment processing, and delivery setup")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - User not authenticated")
    })
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @RequestBody OrderRequest request,
            @Parameter(hidden = true) Principal principal) {
        log.info("Place order request received from user: {}", principal.getName());
        OrderResponse response = orderService.placeOrder(principal.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get order by ID", description = "Retrieves detailed information about a specific order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found and returned"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })


    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @Parameter(description = "ID of the order to retrieve") @PathVariable Long orderId) {
        log.info("Get order request received for orderId: {}", orderId);

        OrderResponse response = orderService.getOrder(orderId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get user's order history", description = "Retrieves all orders for the authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - User not authenticated")
    })
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getUserOrders(@Parameter(hidden = true) Principal principal) {
        log.info("Get user orders request received from user: {}", principal.getName());

        List<OrderResponse> orders = orderService.getUserOrders(principal.getName());
        return ResponseEntity.ok(orders);
    }

    @Operation(summary = "Cancel an order", description = "Cancels an existing order with stock rollback and optional refund")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order cancelled successfully"),
            @ApiResponse(responseCode = "400", description = "Order cannot be cancelled in current status"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - User not authenticated")
    })
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Map<String, String>> cancelOrder(
            @Parameter(description = "ID of the order to cancel") @PathVariable Long orderId,
            @Parameter(hidden = true) Principal principal) {
        log.info("Cancel order request received for orderId: {} from user: {}", orderId, principal.getName());

        orderService.cancelOrder(orderId, principal.getName());
        return ResponseEntity.ok(Map.of(
                "message", "Order cancelled successfully",
                "orderId", orderId.toString()
        ));
    }
}

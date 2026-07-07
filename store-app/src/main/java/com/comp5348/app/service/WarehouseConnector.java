package com.comp5348.app.service;

import com.comp5348.app.dto.StockReservationRequest;
import com.comp5348.app.dto.StockReservationResponse;
import com.comp5348.app.messaging.MessageQueueHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseConnector {

    private final MessageQueueHandler messageQueueHandler;

    public StockReservationResponse reserveStock(String orderId, String productId, Integer quantity) {
        log.info("Broadcasting stock reservation request for order: {}, product: {}, quantity: {}",
                orderId, productId, quantity);

        // Broadcast reservation request to ALL warehouses via queue
        // All warehouses will receive this and compete to fulfill it
        StockReservationRequest request = new StockReservationRequest(); //记得删
        request.setOrderId(orderId);
        request.setWarehouseId(null); // Broadcast to all warehouses
        request.setItems(List.of(
                new StockReservationRequest.StockItem(productId, quantity)
        ));
        request.setTimestamp(LocalDateTime.now());

        messageQueueHandler.sendReservationRequest(request);

        // Wait for first successful response from any warehouse (10 seconds timeout)
        log.info("Waiting for warehouse response for order: {} (timeout: 10s)...", orderId);
        StockReservationResponse response = messageQueueHandler.waitForResponse(orderId, 10);

        // Handle timeout scenario (response is null after 10 seconds)
        if (response == null) {
            log.error("TIMEOUT: No warehouse responded within 10 seconds for order: {}", orderId);
            StockReservationResponse timeoutResponse = new StockReservationResponse();
            timeoutResponse.setOrderId(orderId);
            timeoutResponse.setStatus("failed");
            timeoutResponse.setDetails("Timeout: No warehouse responded within 10 seconds. All warehouses may be down or busy.");
            timeoutResponse.setTimestamp(LocalDateTime.now());
            return timeoutResponse;
        }

        // Handle successful reservation
        if ("reserved".equalsIgnoreCase(response.getStatus())) {
            log.info("Stock reserved successfully by warehouse: {} for order: {}",
                    response.getWarehouseId(), orderId);
            return response;
        }

        // Handle failed reservation (warehouse responded but couldn't fulfill)
        log.warn("Stock reservation failed for order: {} - {}", orderId, response.getDetails());
        return response;
    }

    public void rollbackReservation(String orderId, String reason) {
        log.info("Rolling back stock reservation for order: {}, reason: {}", orderId, reason);
        messageQueueHandler.sendRollbackRequest(orderId, reason);
    }

    public void commitReservation(String orderId, String warehouseId) {
        log.info("Committing stock reservation for order: {}, warehouse: {}", orderId, warehouseId);
        messageQueueHandler.sendCommitRequest(orderId, warehouseId);
    }
}

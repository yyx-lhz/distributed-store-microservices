package com.comp5348.app.controller;

import com.comp5348.app.service.DeliveryStatusHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/delivery")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:8082", "http://127.0.0.1:8082"})
public class DeliveryController {

    private final DeliveryStatusHandler deliveryStatusHandler;

    @PostMapping("/status")
    public ResponseEntity<?> onStatus(@RequestBody Map<String, Object> body){
        try {
            log.info("Received delivery status update: {}", body);

            Object orderIdObj = body.get("orderId");
            String status = String.valueOf(body.get("status"));

            if (orderIdObj == null || status == null || "null".equals(status)) {
                log.error("Invalid payload: orderId or status missing");
                return ResponseEntity.badRequest().body(Map.of("error", "orderId and status are required"));
            }

            Long orderId = orderIdObj instanceof Number
                ? ((Number) orderIdObj).longValue()
                : Long.parseLong(String.valueOf(orderIdObj));

            log.info("Processing delivery status update for order {}: {}", orderId, status);

            deliveryStatusHandler.handleStatusUpdate(orderId, status);

            return ResponseEntity.ok(Map.of("ack", true, "orderId", orderId, "status", status));

        } catch (Exception e) {
            log.error("Error handling delivery status update", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to process status update: " + e.getMessage()));
        }
    }
}

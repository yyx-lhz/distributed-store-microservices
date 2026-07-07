package com.comp5348.delivery.controller;

import com.comp5348.delivery.service.DeliveryStatusService; 
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@CrossOrigin(origins = {"http://localhost:8080","http://127.0.0.1:8080"})
@RestController
@RequestMapping("")
public class DeliveryManager {
    
    private final DeliveryStatusService simulator;

    // recieve the status for the delivery  
    public DeliveryManager (DeliveryStatusService simulator){
        this.simulator = simulator;
    }

    // method called by store: store is to create an new  request for delivery
    // using POST: POST /delivery-service/request
    @PostMapping("/request")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body){
        // orderID
        Long orderId;
        try {
            Object raw = body.get("orderId");
            if (raw == null) return ResponseEntity.badRequest().body(Map.of("error", "orderId is required"));
            orderId = (raw instanceof Number) ? ((Number) raw).longValue() : Long.valueOf(String.valueOf(raw));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "orderId must be a number"));
        }
        System.out.println("Delivery service accept orderId:" + orderId);

        simulator.start(orderId);
        return ResponseEntity.accepted().body(Map.of("accepted",true, "orderId",orderId));
    }

    // Update the status
    @PostMapping("/update")
    public ResponseEntity<?> update(@RequestBody Map<String, Object> body){
        // orderID
        Long orderId;
        try {
            Object raw = body.get("orderId");
            if (raw == null) return ResponseEntity.badRequest().body(Map.of("error", "orderId is required"));
            orderId = (raw instanceof Number) ? ((Number) raw).longValue() : Long.valueOf(String.valueOf(raw));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "orderId must be a number"));
        }
        String newStatus = String.valueOf(body.get("status"));
        if (newStatus == null || "null".equalsIgnoreCase(newStatus) || newStatus.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "status is required"));
        }
        newStatus = newStatus.trim();

        simulator.updateStatus(orderId, newStatus);
        return ResponseEntity.accepted().body(Map.of("updated",true, "orderId",orderId,"newStatus", newStatus));
    }

    // get the status
    @GetMapping("/status/{orderId}")
    public ResponseEntity<?> get(@PathVariable Long orderId){
        // orderID
        var s = simulator.getStatus(orderId);
        return ResponseEntity.ok(Map.of(
            "orderId", orderId,
            "status", s == null ? "UNKNOWN" : s.toString()  
        ));
    }

}


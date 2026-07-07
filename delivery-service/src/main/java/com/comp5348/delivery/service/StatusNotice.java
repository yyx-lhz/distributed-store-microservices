package com.comp5348.delivery.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class StatusNotice {

    private final RestTemplate restTemplate;

    public StatusNotice(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    public void sendNotification(Long orderId, String status) {
        String callback = "http://localhost:8080/store-app/delivery/status";
        // load the status 
        Map<String, Object> showStatus = Map.of("orderId",orderId,"status", status);
        // handle error
        try {
            restTemplate.postForObject(callback, showStatus, String.class);
            System.out.print("Sent:"+ showStatus);
        } catch (Exception e){
            System.err.println("Failed to show the status for order:" + orderId);
        }

        try {
            restTemplate.postForObject("http://localhost:8083/email-service/send", showStatus, String.class);
            System.out.println("[INFO] Sent email notification: " + showStatus);
        } catch (Exception e) {
            System.err.println("[WARN] Failed to notify EmailService for order " + orderId);
        }

    }
}

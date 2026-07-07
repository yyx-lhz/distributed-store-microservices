package com.comp5348.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryConnector {

    private final RestTemplate restTemplate;

    @Value("${delivery.service.url:http://localhost:8082/delivery-service}")
    private String deliveryServiceUrl;

    public boolean requestDelivery(String orderId) {
        try {
            String url = deliveryServiceUrl + "/request";
            Map<String, Object> request = Map.of("orderId", orderId);

            restTemplate.postForObject(url, request, Map.class);
            log.info("Delivery requested for order: {}", orderId);
            return true;
        } catch (Exception e) {
            log.error("Failed to request delivery for order: {}", orderId, e);
            return false;
        }
    }
}

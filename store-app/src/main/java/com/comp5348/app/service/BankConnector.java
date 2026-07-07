package com.comp5348.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class BankConnector {
    
    private final RestTemplate restTemplate;
    
    @Value("${bank.service.url:http://localhost:8081/bank-service}")
    private String bankServiceUrl;
    
    public boolean processPayment(String orderId, String customerAccount, BigDecimal amount) {
        try {
            String url = bankServiceUrl + "/bank/payment";
            
            Map<String, Object> request = new HashMap<>();
            request.put("orderId", orderId);
            request.put("fromAccount", customerAccount);
            request.put("toAccount", "STORE_ACCOUNT");
            request.put("amount", amount);
            
            log.info("Calling bank service for payment: orderId={}, amount={}", orderId, amount);
            
            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);
            
            if (response != null && "SUCCESS".equals(response.get("status"))) {
                log.info("Payment successful for order: {}", orderId);
                return true;
            } else {
                String message = response != null ? (String) response.get("message") : "Unknown error";
                log.error("Payment failed for order: {}, message: {}", orderId, message);
                return false;
            }
        } catch (Exception e) {
            log.error("Error calling bank service for order: {}", orderId, e);
            return false;
        }
    }
    
    public boolean processRefund(String orderId, String customerAccount, BigDecimal amount) {
        try {
            String url = bankServiceUrl + "/bank/refund";

            Map<String, Object> request = new HashMap<>();
            request.put("orderId", orderId);
            request.put("fromAccount", customerAccount);
            request.put("toAccount", "STORE_ACCOUNT");
            request.put("amount", amount);

            log.info("Calling bank service for refund: orderId={}, amount={}", orderId, amount);

            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

            if (response != null && "SUCCESS".equals(response.get("status"))) {
                log.info("Refund successful for order: {}", orderId);
                return true;
            } else {
                String message = response != null ? (String) response.get("message") : "Unknown error";
                log.error("Refund failed for order: {}, message: {}", orderId, message);
                return false;
            }
        } catch (Exception e) {
            log.error("Error calling bank service for refund of order: {}", orderId, e);
            return false;
        }
    }

    public String createBankAccount(String username, BigDecimal initialBalance) {
        try {
            String url = bankServiceUrl + "/bank/accounts";
            String accountNumber = "CUSTOMER_" + username.toUpperCase();

            Map<String, Object> request = new HashMap<>();
            request.put("accountNumber", accountNumber);
            request.put("accountHolder", username);
            request.put("initialBalance", initialBalance);

            log.info("Creating bank account for user: {}, accountNumber={}, initialBalance={}",
                     username, accountNumber, initialBalance);

            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

            if (response != null && "SUCCESS".equals(response.get("status"))) {
                log.info("Bank account created successfully: {}", accountNumber);
                return accountNumber;
            } else {
                String message = response != null ? (String) response.get("message") : "Unknown error";
                log.error("Bank account creation failed for user: {}, message: {}", username, message);
                return null;
            }
        } catch (Exception e) {
            log.error("Error creating bank account for user: {}", username, e);
            return null;
        }
    }
}

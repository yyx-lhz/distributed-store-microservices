package com.comp5348.app.service;

import com.comp5348.app.dto.EmailRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationManager {

    private final RestTemplate restTemplate;

    private static final String EMAIL_SERVICE_URL = "http://localhost:8083/email-service";

    @Async
    @Retryable(
            backoff = @Backoff(delay = 2000)
    )
    public void sendOrderConfirmation(String email, String orderId, String totalPrice) {
        log.info("Sending order confirmation email for order: {}", orderId);

        String subject = "Order Confirmation - " + orderId;
        String body = String.format(
                """
                        Thank you for your order!
                        
                        Order ID: %s
                        Total Price: $%s
                        
                        Your order has been confirmed and is being processed.
                        
                        Best regards,
                        Store Team""",
                orderId, totalPrice
        );

        sendEmail(email, subject, body);
    }

    @Async
    @Retryable(
            backoff = @Backoff(delay = 2000)
    )
    public void sendDeliveryUpdate(String email, String orderId, String status) {
        log.info("Sending delivery update email for order: {}, status: {}", orderId, status);

        String subject = "Delivery Update - " + orderId;
        String body = String.format(
                """
                        Your order status has been updated!
                        
                        Order ID: %s
                        Status: %s
                        
                        Best regards,
                        Store Team""",
                orderId, status
        );

        sendEmail(email, subject, body);
    }

    @Async
    @Retryable(
            backoff = @Backoff(delay = 2000)
    )
    public void sendOrderCancellation(String email, String orderId, String reason) {
        log.info("Sending order cancellation email for order: {}", orderId);

        String subject = "Order Cancelled - " + orderId;
        String body = String.format(
                """
                        Your order has been cancelled.
                        
                        Order ID: %s
                        Reason: %s
                        
                        If you have any questions, please contact our support team.
                        
                        Best regards,
                        Store Team""",
                orderId, reason
        );

        sendEmail(email, subject, body);
    }

    @Async
    @Retryable(
            backoff = @Backoff(delay = 2000)
    )
    public void sendOrderFailure(String email, String orderId, String reason) {
        log.info("Sending order failure email for order: {}", orderId);

        String subject = "Order Failed - " + orderId;
        String body = String.format(
                """
                        Unfortunately, your order could not be completed.
                        
                        Order ID: %s
                        Reason: %s
                        
                        Please try again or contact our support team.
                        
                        Best regards,
                        Store Team""",
                orderId, reason
        );

        sendEmail(email, subject, body);
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            EmailRequest request = new EmailRequest(to, subject, body);
            String url = EMAIL_SERVICE_URL + "/api/emails/send";

            restTemplate.postForObject(url, request, String.class);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Error sending email to: {}", to, e);
            throw new RuntimeException("Email sending failed: " + e.getMessage(), e);
        }
    }
}

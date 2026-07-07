package com.comp5348.email.controller;

import com.comp5348.email.dto.EmailRequest;
import com.comp5348.email.dto.EmailResponse;
import com.comp5348.email.entity.Email;
import com.comp5348.email.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EmailController - REST API endpoints for email operations
 * Provides endpoints for:
 * - Sending emails (EmailSender)
 * - Retrieving email logs (EmailLogger)
 * - Email statistics (EmailLogger)
 */
@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
@Slf4j
public class EmailController {

    private final EmailService emailService;

    /**
     * EmailSender: Send email notification
     * Expected by NotificationManager at /api/emails/send
     */
    @PostMapping("/send")
    public ResponseEntity<EmailResponse> sendEmail(@RequestBody EmailRequest request) {
        log.info("Received email send request for: {}", request.getTo());

        if (request.getTo() == null || request.getTo().isBlank()) {
            return ResponseEntity.badRequest()
                .body(new EmailResponse(null, "FAILED", "Recipient email is required", null));
        }

        if (request.getSubject() == null || request.getSubject().isBlank()) {
            return ResponseEntity.badRequest()
                .body(new EmailResponse(null, "FAILED", "Subject is required", null));
        }

        EmailResponse response = emailService.sendEmail(request);

        if ("SENT".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * EmailLogger: Get all email logs
     */
    @GetMapping("/logs")
    public ResponseEntity<List<Email>> getAllEmailLogs() {
        log.info("Retrieving all email logs");
        List<Email> logs = emailService.getAllEmailLogs();
        return ResponseEntity.ok(logs);
    }

    /**
     * EmailLogger: Get email logs by recipient
     */
    @GetMapping("/logs/recipient/{email}")
    public ResponseEntity<List<Email>> getEmailLogsByRecipient(@PathVariable String email) {
        log.info("Retrieving email logs for recipient: {}", email);
        List<Email> logs = emailService.getEmailLogsByRecipient(email);
        return ResponseEntity.ok(logs);
    }

    /**
     * EmailLogger: Get email logs by status
     */
    @GetMapping("/logs/status/{status}")
    public ResponseEntity<List<Email>> getEmailLogsByStatus(@PathVariable Email.EmailStatus status) {
        log.info("Retrieving email logs with status: {}", status);
        List<Email> logs = emailService.getEmailLogsByStatus(status);
        return ResponseEntity.ok(logs);
    }

    /**
     * EmailLogger: Get email statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<EmailService.EmailStats> getEmailStats() {
        log.info("Retrieving email statistics");
        EmailService.EmailStats stats = emailService.getEmailStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Email Service is running");
    }
}

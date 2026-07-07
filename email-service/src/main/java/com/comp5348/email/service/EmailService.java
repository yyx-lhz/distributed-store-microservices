package com.comp5348.email.service;

import com.comp5348.email.dto.EmailRequest;
import com.comp5348.email.dto.EmailResponse;
import com.comp5348.email.entity.Email;
import com.comp5348.email.repository.EmailRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * EmailService - Combines EmailSender and EmailLogger functionality
 * EmailSender: Sends email notifications (console-based simulation)
 * EmailLogger: Logs all outgoing email requests to database
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final EmailRepository emailRepository;

    /**
     * EmailSender functionality: Send email and log the request
     * Simulates email sending by printing to console
     */
    @Transactional
    public EmailResponse sendEmail(EmailRequest request) {
        log.info("EmailSender - Processing email request to: {}", request.getTo());

        Email emailLog = new Email();
        emailLog.setRecipientEmail(request.getTo());
        emailLog.setSubject(request.getSubject());
        emailLog.setBody(request.getBody());

        try {
            // EmailSender: Simulate email sending (console output)
            simulateEmailSending(request);

            // EmailLogger: Log successful email
            emailLog.setStatus(Email.EmailStatus.SENT);
            emailLog = emailRepository.save(emailLog);

            log.info("EmailLogger - Email logged successfully with ID: {}", emailLog.getId());

            return new EmailResponse(
                emailLog.getId(),
                "SENT",
                "Email sent successfully",
                emailLog.getSentAt()
            );

        } catch (Exception e) {
            // EmailLogger: Log failed email
            log.error("EmailSender - Failed to send email to {}: {}", request.getTo(), e.getMessage());
            emailLog.setStatus(Email.EmailStatus.FAILED);
            emailLog.setErrorMessage(e.getMessage());
            emailLog = emailRepository.save(emailLog);

            return new EmailResponse(
                emailLog.getId(),
                "FAILED",
                "Failed to send email: " + e.getMessage(),
                emailLog.getSentAt()
            );
        }
    }

    /**
     * EmailSender: Simulate email sending by printing to console
     */
    private void simulateEmailSending(EmailRequest request) {
        log.info("""
                        
                        =================================================================
                                            EMAIL SENT (SIMULATED)                      \s
                        =================================================================
                        To: {}
                        Subject: {}
                        -----------------------------------------------------------------
                        {}
                        =================================================================
                        Sent at: {}
                        =================================================================
                        """,
            request.getTo(),
            request.getSubject(),
            request.getBody(),
            LocalDateTime.now()
        );
    }

    /**
     * EmailLogger: Retrieve all email logs
     */
    @Transactional(readOnly = true)
    public List<Email> getAllEmailLogs() {
        log.info("EmailLogger - Retrieving all email logs");
        return emailRepository.findAll();
    }

    /**
     * EmailLogger: Retrieve email logs by recipient
     */
    @Transactional(readOnly = true)
    public List<Email> getEmailLogsByRecipient(String recipientEmail) {
        log.info("EmailLogger - Retrieving email logs for recipient: {}", recipientEmail);
        return emailRepository.findByRecipientEmail(recipientEmail);
    }

    /**
     * EmailLogger: Retrieve email logs by status
     */
    @Transactional(readOnly = true)
    public List<Email> getEmailLogsByStatus(Email.EmailStatus status) {
        log.info("EmailLogger - Retrieving email logs with status: {}", status);
        return emailRepository.findByStatus(status);
    }

    /**
     * EmailLogger: Get email statistics
     */
    @Transactional(readOnly = true)
    public EmailStats getEmailStats() {
        long totalSent = emailRepository.countByStatus(Email.EmailStatus.SENT);
        long totalFailed = emailRepository.countByStatus(Email.EmailStatus.FAILED);
        long total = emailRepository.count();

        log.info("EmailLogger - Email stats: Total={}, Sent={}, Failed={}", total, totalSent, totalFailed);

        return new EmailStats(total, totalSent, totalFailed);
    }

    /**
     * EmailLogger: Email statistics DTO
     */
    public record EmailStats(long total, long sent, long failed) {}
}

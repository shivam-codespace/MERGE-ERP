package com.mergeerp.notificationservice.service;

import com.mergeerp.notificationservice.exception.NotificationSendException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Email sender service with circuit breaker support
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailSenderService {
    
    private final JavaMailSender mailSender;
    
    @Value("${notification.email.from:noreply@mergeerp.com}")
    private String fromEmail;
    
    @Value("${notification.email.from-name:MergeERP School System}")
    private String fromName;
    
    /**
     * Send email with circuit breaker protection
     * 
     * @param to Recipient email address
     * @param subject Email subject
     * @param body Email body (HTML supported)
     * @return Provider message ID
     */
    @CircuitBreaker(name = "emailService", fallbackMethod = "sendEmailFallback")
    public String sendEmail(String to, String subject, String body) {
        try {
            log.info("Sending email to: {}", to);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, fromName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true); // true = HTML
            
            mailSender.send(message);
            
            String messageId = message.getMessageID();
            log.info("Email sent successfully to: {} with message ID: {}", to, messageId);
            
            return messageId;
            
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
            throw new NotificationSendException(
                    "Failed to send email: " + e.getMessage(),
                    "SMTP",
                    "EMAIL_SEND_FAILED",
                    e
            );
        }
    }
    
    /**
     * Fallback method when circuit breaker is open
     */
    private String sendEmailFallback(String to, String subject, String body, Exception e) {
        log.error("Circuit breaker open for email service. Email to {} not sent.", to);
        throw new NotificationSendException(
                "Email service unavailable (circuit breaker open)",
                "SMTP",
                "CIRCUIT_BREAKER_OPEN",
                e
        );
    }
}

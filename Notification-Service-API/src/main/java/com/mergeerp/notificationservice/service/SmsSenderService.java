package com.mergeerp.notificationservice.service;

import com.mergeerp.notificationservice.exception.NotificationSendException;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

/**
 * SMS sender service using Twilio with circuit breaker support
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@Slf4j
public class SmsSenderService {
    
    @Value("${twilio.account-sid}")
    private String accountSid;
    
    @Value("${twilio.auth-token}")
    private String authToken;
    
    @Value("${twilio.phone-number}")
    private String fromNumber;
    
    @Value("${twilio.enabled:true}")
    private boolean enabled;
    
    @PostConstruct
    public void init() {
        if (enabled && accountSid != null && !accountSid.isBlank()) {
            try {
                Twilio.init(accountSid, authToken);
                log.info("Twilio SMS service initialized successfully");
            } catch (Exception e) {
                log.error("Failed to initialize Twilio: {}", e.getMessage());
            }
        } else {
            log.warn("Twilio SMS service is disabled or not configured");
        }
    }
    
    /**
     * Send SMS with circuit breaker protection
     * 
     * @param to Recipient phone number (E.164 format)
     * @param messageBody SMS message body
     * @return Provider message SID
     */
    @CircuitBreaker(name = "smsService", fallbackMethod = "sendSmsFallback")
    public String sendSms(String to, String messageBody) {
        if (!enabled) {
            throw new NotificationSendException(
                    "SMS service is disabled",
                    "Twilio",
                    "SMS_SERVICE_DISABLED"
            );
        }
        
        try {
            log.info("Sending SMS to: {}", to);
            
            Message message = Message.creator(
                    new PhoneNumber(to),
                    new PhoneNumber(fromNumber),
                    messageBody
            ).create();
            
            String messageSid = message.getSid();
            log.info("SMS sent successfully to: {} with SID: {}", to, messageSid);
            
            return messageSid;
            
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", to, e.getMessage(), e);
            throw new NotificationSendException(
                    "Failed to send SMS: " + e.getMessage(),
                    "Twilio",
                    "SMS_SEND_FAILED",
                    e
            );
        }
    }
    
    /**
     * Fallback method when circuit breaker is open
     */
    private String sendSmsFallback(String to, String messageBody, Exception e) {
        log.error("Circuit breaker open for SMS service. SMS to {} not sent.", to);
        throw new NotificationSendException(
                "SMS service unavailable (circuit breaker open)",
                "Twilio",
                "CIRCUIT_BREAKER_OPEN",
                e
        );
    }
}

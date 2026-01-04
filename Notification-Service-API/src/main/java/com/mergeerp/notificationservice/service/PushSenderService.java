package com.mergeerp.notificationservice.service;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.mergeerp.notificationservice.exception.NotificationSendException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.FileInputStream;

/**
 * Push notification sender service using Firebase Cloud Messaging with circuit breaker support
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@Slf4j
public class PushSenderService {
    
    @Value("${firebase.credentials-path:}")
    private String credentialsPath;
    
    @Value("${firebase.enabled:true}")
    private boolean enabled;
    
    private boolean initialized = false;
    
    @PostConstruct
    public void init() {
        if (enabled && credentialsPath != null && !credentialsPath.isBlank()) {
            try {
                FileInputStream serviceAccount = new FileInputStream(credentialsPath);
                
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();
                
                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(options);
                }
                
                initialized = true;
                log.info("Firebase push notification service initialized successfully");
            } catch (Exception e) {
                log.error("Failed to initialize Firebase: {}", e.getMessage());
                initialized = false;
            }
        } else {
            log.warn("Firebase push notification service is disabled or not configured");
        }
    }
    
    /**
     * Send push notification with circuit breaker protection
     * 
     * @param deviceToken Recipient device token
     * @param title Notification title
     * @param body Notification body
     * @return Provider message ID
     */
    @CircuitBreaker(name = "pushService", fallbackMethod = "sendPushFallback")
    public String sendPush(String deviceToken, String title, String body) {
        if (!enabled || !initialized) {
            throw new NotificationSendException(
                    "Push notification service is disabled or not initialized",
                    "FCM",
                    "PUSH_SERVICE_DISABLED"
            );
        }
        
        try {
            log.info("Sending push notification to device token: {}", 
                    deviceToken.substring(0, Math.min(10, deviceToken.length())) + "...");
            
            Message message = Message.builder()
                    .setToken(deviceToken)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .build();
            
            String messageId = FirebaseMessaging.getInstance().send(message);
            log.info("Push notification sent successfully with message ID: {}", messageId);
            
            return messageId;
            
        } catch (Exception e) {
            log.error("Failed to send push notification: {}", e.getMessage(), e);
            throw new NotificationSendException(
                    "Failed to send push notification: " + e.getMessage(),
                    "FCM",
                    "PUSH_SEND_FAILED",
                    e
            );
        }
    }
    
    /**
     * Fallback method when circuit breaker is open
     */
    private String sendPushFallback(String deviceToken, String title, String body, Exception e) {
        log.error("Circuit breaker open for push notification service.");
        throw new NotificationSendException(
                "Push notification service unavailable (circuit breaker open)",
                "FCM",
                "CIRCUIT_BREAKER_OPEN",
                e
        );
    }
}

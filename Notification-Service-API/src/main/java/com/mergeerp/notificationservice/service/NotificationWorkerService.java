package com.mergeerp.notificationservice.service;

import com.mergeerp.notificationservice.entity.DeliveryAttempt;
import com.mergeerp.notificationservice.entity.Notification;
import com.mergeerp.notificationservice.enums.NotificationStatus;
import com.mergeerp.notificationservice.exception.NotificationSendException;
import com.mergeerp.notificationservice.repository.DeliveryAttemptRepository;
import com.mergeerp.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Worker service for async notification delivery with retry and DLQ support
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationWorkerService {
    
    private final NotificationRepository notificationRepository;
    private final DeliveryAttemptRepository deliveryAttemptRepository;
    private final EmailSenderService emailSenderService;
    private final SmsSenderService smsSenderService;
    private final PushSenderService pushSenderService;
    
    @Value("${notification.retry.max-attempts:3}")
    private int maxRetryAttempts;
    
    /**
     * Process a single notification asynchronously
     * 
     * @param notificationId Notification ID to process
     */
    @Async("notificationExecutor")
    @Transactional
    public void processNotification(UUID notificationId) {
        log.info("Processing notification: {}", notificationId);
        
        Notification notification = notificationRepository.findById(notificationId)
                .orElse(null);
        
        if (notification == null) {
            log.error("Notification not found: {}", notificationId);
            return;
        }
        
        // Skip if already sent or cancelled
        if (notification.getStatus() == NotificationStatus.SENT ||
            notification.getStatus() == NotificationStatus.CANCELLED) {
            log.info("Notification {} already processed (status: {})", notificationId, notification.getStatus());
            return;
        }
        
        long startTime = System.currentTimeMillis();
        DeliveryAttempt attempt = DeliveryAttempt.builder()
                .notificationId(notificationId)
                .attemptNumber(notification.getRetryCount() + 1)
                .correlationId(notification.getCorrelationId())
                .build();
        
        try {
            String providerMessageId = null;
            String provider = null;
            
            // Send via appropriate channel
            switch (notification.getType()) {
                case EMAIL:
                    provider = "SMTP";
                    providerMessageId = emailSenderService.sendEmail(
                            notification.getRecipientEmail(),
                            notification.getSubject(),
                            notification.getMessage()
                    );
                    break;
                    
                case SMS:
                    provider = "Twilio";
                    providerMessageId = smsSenderService.sendSms(
                            notification.getRecipientPhone(),
                            notification.getMessage()
                    );
                    break;
                    
                case PUSH:
                    provider = "FCM";
                    providerMessageId = pushSenderService.sendPush(
                            notification.getRecipientDeviceToken(),
                            notification.getSubject(),
                            notification.getMessage()
                    );
                    break;
                    
                case IN_APP:
                    // In-app notifications are just stored in DB
                    provider = "IN_APP";
                    providerMessageId = notificationId.toString();
                    break;
                    
                default:
                    throw new NotificationSendException(
                            "Unsupported notification type: " + notification.getType(),
                            "UNKNOWN",
                            "UNSUPPORTED_TYPE"
                    );
            }
            
            // Success
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            notification.setProvider(provider);
            notification.setProviderMessageId(providerMessageId);
            notification.setErrorMessage(null);
            
            attempt.setProvider(provider);
            attempt.setStatus("SUCCESS");
            attempt.setProviderMessageId(providerMessageId);
            attempt.setStatusCode(200);
            
            log.info("Notification {} sent successfully via {}", notificationId, provider);
            
        } catch (NotificationSendException e) {
            // Failure - handle retry logic
            handleFailure(notification, attempt, e);
        } catch (Exception e) {
            // Unexpected error
            log.error("Unexpected error processing notification {}: {}", notificationId, e.getMessage(), e);
            NotificationSendException nse = new NotificationSendException(
                    "Unexpected error: " + e.getMessage(),
                    "UNKNOWN",
                    "UNEXPECTED_ERROR",
                    e
            );
            handleFailure(notification, attempt, nse);
        }
        
        // Record delivery attempt
        attempt.setDurationMs(System.currentTimeMillis() - startTime);
        attempt.setAttemptedAt(LocalDateTime.now());
        deliveryAttemptRepository.save(attempt);
        
        // Save notification
        notificationRepository.save(notification);
    }
    
    /**
     * Handle notification delivery failure with retry logic
     */
    private void handleFailure(Notification notification, DeliveryAttempt attempt, NotificationSendException e) {
        log.error("Notification {} delivery failed: {}", notification.getId(), e.getMessage());
        
        notification.setRetryCount(notification.getRetryCount() + 1);
        notification.setErrorMessage(e.getMessage());
        
        if (notification.getRetryCount() >= maxRetryAttempts) {
            // Move to DLQ after max retries
            notification.setStatus(NotificationStatus.DLQ);
            notification.setNextRetryAt(null);
            log.warn("Notification {} moved to DLQ after {} attempts", 
                    notification.getId(), notification.getRetryCount());
        } else {
            // Schedule retry with exponential backoff
            notification.setStatus(NotificationStatus.FAILED);
            long delaySeconds = (long) Math.pow(2, notification.getRetryCount()) * 60; // 1min, 2min, 4min
            notification.setNextRetryAt(LocalDateTime.now().plusSeconds(delaySeconds));
            log.info("Notification {} will be retried in {} seconds (attempt {}/{})",
                    notification.getId(), delaySeconds, notification.getRetryCount(), maxRetryAttempts);
        }
        
        attempt.setProvider(e.getProvider());
        attempt.setStatus("FAILED");
        attempt.setErrorCode(e.getErrorCode());
        attempt.setErrorMessage(e.getMessage());
        attempt.setStatusCode(500);
    }
    
    /**
     * Scheduled job to process pending notifications
     * Runs every 10 seconds
     */
    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void processPendingNotifications() {
        List<Notification> pending = notificationRepository.findByStatus(NotificationStatus.PENDING);
        
        if (!pending.isEmpty()) {
            log.info("Found {} pending notifications to process", pending.size());
            for (Notification notification : pending) {
                processNotification(notification.getId());
            }
        }
    }
    
    /**
     * Scheduled job to retry failed notifications
     * Runs every 1 minute
     */
    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void retryFailedNotifications() {
        List<Notification> toRetry = notificationRepository.findNotificationsReadyForRetry(
                LocalDateTime.now(), maxRetryAttempts);
        
        if (!toRetry.isEmpty()) {
            log.info("Found {} notifications ready for retry", toRetry.size());
            for (Notification notification : toRetry) {
                processNotification(notification.getId());
            }
        }
    }
    
    /**
     * Scheduled job to process scheduled notifications
     * Runs every 30 seconds
     */
    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void processScheduledNotifications() {
        List<Notification> scheduled = notificationRepository.findScheduledNotificationsReadyForDelivery(
                LocalDateTime.now());
        
        if (!scheduled.isEmpty()) {
            log.info("Found {} scheduled notifications ready for delivery", scheduled.size());
            for (Notification notification : scheduled) {
                notification.setStatus(NotificationStatus.PENDING);
                notificationRepository.save(notification);
                processNotification(notification.getId());
            }
        }
    }
    
    /**
     * Scheduled job to cleanup old notifications and delivery attempts
     * Runs daily at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupOldRecords() {
        log.info("Starting cleanup of old notification records");
        
        // Delete notifications older than 90 days
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(90);
        List<Notification> oldNotifications = notificationRepository.findOldNotifications(cutoffDate);
        
        if (!oldNotifications.isEmpty()) {
            log.info("Deleting {} old notifications", oldNotifications.size());
            notificationRepository.deleteAll(oldNotifications);
        }
        
        // Delete delivery attempts older than 90 days
        List<DeliveryAttempt> oldAttempts = deliveryAttemptRepository.findOldDeliveryAttempts(cutoffDate);
        
        if (!oldAttempts.isEmpty()) {
            log.info("Deleting {} old delivery attempts", oldAttempts.size());
            deliveryAttemptRepository.deleteAll(oldAttempts);
        }
        
        log.info("Cleanup completed");
    }
}

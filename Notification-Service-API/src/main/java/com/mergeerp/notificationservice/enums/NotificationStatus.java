package com.mergeerp.notificationservice.enums;

/**
 * Notification delivery status lifecycle
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public enum NotificationStatus {
    /**
     * Notification created and queued for delivery
     */
    PENDING,
    
    /**
     * Notification successfully sent to provider
     */
    SENT,
    
    /**
     * Notification delivery failed (will retry)
     */
    FAILED,
    
    /**
     * Notification is being retried after failure
     */
    RETRY,
    
    /**
     * Notification moved to Dead Letter Queue after max retries
     */
    DLQ,
    
    /**
     * Notification cancelled before delivery
     */
    CANCELLED,
    
    /**
     * Notification scheduled for future delivery
     */
    SCHEDULED
}

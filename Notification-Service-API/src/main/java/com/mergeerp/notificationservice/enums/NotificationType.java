package com.mergeerp.notificationservice.enums;

/**
 * Notification channel types supported by the system
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public enum NotificationType {
    /**
     * Email notification via SMTP
     */
    EMAIL,
    
    /**
     * SMS notification via Twilio
     */
    SMS,
    
    /**
     * Push notification via Firebase Cloud Messaging
     */
    PUSH,
    
    /**
     * In-app notification (stored in database only)
     */
    IN_APP,
    
    /**
     * Webhook notification to external systems
     */
    WEBHOOK,
    
    /**
     * WhatsApp notification via Twilio WhatsApp API
     */
    WHATSAPP
}

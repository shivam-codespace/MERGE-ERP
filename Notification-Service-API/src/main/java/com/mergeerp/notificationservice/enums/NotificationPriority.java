package com.mergeerp.notificationservice.enums;

/**
 * Notification priority levels for queue processing
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public enum NotificationPriority {
    /**
     * Critical priority - process immediately
     */
    HIGH,
    
    /**
     * Normal priority - standard processing
     */
    MEDIUM,
    
    /**
     * Low priority - can be delayed
     */
    LOW
}

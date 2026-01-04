package com.mergeerp.notificationservice.exception;

/**
 * Exception thrown when notification sending fails
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class NotificationSendException extends RuntimeException {
    
    private final String provider;
    private final String errorCode;
    
    public NotificationSendException(String message) {
        super(message);
        this.provider = null;
        this.errorCode = null;
    }
    
    public NotificationSendException(String message, Throwable cause) {
        super(message, cause);
        this.provider = null;
        this.errorCode = null;
    }
    
    public NotificationSendException(String message, String provider, String errorCode) {
        super(message);
        this.provider = provider;
        this.errorCode = errorCode;
    }
    
    public NotificationSendException(String message, String provider, String errorCode, Throwable cause) {
        super(message, cause);
        this.provider = provider;
        this.errorCode = errorCode;
    }
    
    public String getProvider() {
        return provider;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}

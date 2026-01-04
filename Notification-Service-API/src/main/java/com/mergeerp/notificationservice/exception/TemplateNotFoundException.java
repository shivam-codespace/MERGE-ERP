package com.mergeerp.notificationservice.exception;

/**
 * Exception thrown when a notification template is not found
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class TemplateNotFoundException extends RuntimeException {
    
    public TemplateNotFoundException(String message) {
        super(message);
    }
    
    public TemplateNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.mergeerp.notificationservice.exception;

/**
 * Exception thrown when user attempts unauthorized access
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class UnauthorizedAccessException extends RuntimeException {
    
    public UnauthorizedAccessException(String message) {
        super(message);
    }
    
    public UnauthorizedAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}

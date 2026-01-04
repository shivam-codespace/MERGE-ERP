package com.mergeerp.notificationservice.exception;

/**
 * Exception thrown for business rule violations
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class BusinessException extends RuntimeException {
    
    public BusinessException(String message) {
        super(message);
    }
    
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}

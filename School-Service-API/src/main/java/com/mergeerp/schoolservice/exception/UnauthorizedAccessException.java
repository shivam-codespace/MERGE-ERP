package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when unauthorized access is attempted
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class UnauthorizedAccessException extends RuntimeException {
    
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}

package com.mergeerp.transportservice.exception;

/**
 * Unauthorized Access Exception
 * Thrown when a user attempts to access resources they don't have permission for
 */
public class UnauthorizedAccessException extends RuntimeException {
    
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}

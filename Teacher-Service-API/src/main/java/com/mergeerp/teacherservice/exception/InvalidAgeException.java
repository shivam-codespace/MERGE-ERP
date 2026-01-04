package com.mergeerp.teacherservice.exception;

/**
 * Exception thrown when teacher age is invalid (must be 21+)
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class InvalidAgeException extends RuntimeException {
    
    public InvalidAgeException(String message) {
        super(message);
    }
    
    public InvalidAgeException(String message, Throwable cause) {
        super(message, cause);
    }
}

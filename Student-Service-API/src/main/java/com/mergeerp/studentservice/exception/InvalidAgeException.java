package com.mergeerp.studentservice.exception;

/**
 * Exception thrown when student age is invalid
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

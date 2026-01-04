package com.mergeerp.studentservice.exception;

/**
 * Exception thrown when invalid status transition is attempted
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class InvalidStatusTransitionException extends RuntimeException {
    
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
    
    public InvalidStatusTransitionException(String message, Throwable cause) {
        super(message, cause);
    }
}

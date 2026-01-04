package com.mergeerp.transportservice.exception;

/**
 * Assignment Not Found Exception
 * Thrown when a student transport assignment is not found
 */
public class AssignmentNotFoundException extends RuntimeException {
    
    public AssignmentNotFoundException(String message) {
        super(message);
    }
}

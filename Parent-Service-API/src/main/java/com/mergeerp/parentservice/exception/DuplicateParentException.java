package com.mergeerp.parentservice.exception;

/**
 * Exception thrown when attempting to create a duplicate parent (email already exists)
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class DuplicateParentException extends RuntimeException {
    
    public DuplicateParentException(String message) {
        super(message);
    }
    
    public DuplicateParentException(String message, Throwable cause) {
        super(message, cause);
    }
}

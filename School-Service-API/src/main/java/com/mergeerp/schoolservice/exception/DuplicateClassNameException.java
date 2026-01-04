package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when duplicate class name is detected
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class DuplicateClassNameException extends RuntimeException {
    
    public DuplicateClassNameException(String message) {
        super(message);
    }
}

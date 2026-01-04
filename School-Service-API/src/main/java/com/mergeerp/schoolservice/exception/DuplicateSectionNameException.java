package com.mergeerp.schoolservice.exception;

/**
 * Exception thrown when duplicate section name is detected
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class DuplicateSectionNameException extends RuntimeException {
    
    public DuplicateSectionNameException(String message) {
        super(message);
    }
}

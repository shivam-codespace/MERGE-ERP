package com.mergeerp.teacherservice.exception;

/**
 * Exception thrown when duplicate employee ID is detected
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class DuplicateEmployeeIdException extends RuntimeException {
    
    public DuplicateEmployeeIdException(String message) {
        super(message);
    }
    
    public DuplicateEmployeeIdException(String message, Throwable cause) {
        super(message, cause);
    }
}

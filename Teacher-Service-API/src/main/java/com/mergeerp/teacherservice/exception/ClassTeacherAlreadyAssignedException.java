package com.mergeerp.teacherservice.exception;

/**
 * Exception thrown when trying to assign a class teacher to a class-section that already has one
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public class ClassTeacherAlreadyAssignedException extends RuntimeException {
    
    public ClassTeacherAlreadyAssignedException(String message) {
        super(message);
    }
    
    public ClassTeacherAlreadyAssignedException(String message, Throwable cause) {
        super(message, cause);
    }
}

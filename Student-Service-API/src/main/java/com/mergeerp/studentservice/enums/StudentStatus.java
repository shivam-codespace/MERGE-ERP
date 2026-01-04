package com.mergeerp.studentservice.enums;

/**
 * Student status enum
 * Represents the lifecycle status of a student
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public enum StudentStatus {
    /**
     * Student is currently enrolled and active
     */
    ACTIVE,
    
    /**
     * Student is temporarily inactive (e.g., on leave)
     */
    INACTIVE,
    
    /**
     * Student has been transferred to another school
     */
    TRANSFERRED,
    
    /**
     * Student has graduated/completed the course
     */
    GRADUATED,
    
    /**
     * Student record has been soft-deleted
     */
    DELETED
}

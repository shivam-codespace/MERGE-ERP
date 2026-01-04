package com.mergeerp.teacherservice.enums;

/**
 * Teacher status enum
 * Represents the lifecycle status of a teacher
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public enum TeacherStatus {
    /**
     * Teacher is currently active and working
     */
    ACTIVE,
    
    /**
     * Teacher is temporarily inactive (on leave, sabbatical)
     */
    INACTIVE,
    
    /**
     * Teacher is suspended (disciplinary action)
     */
    SUSPENDED,
    
    /**
     * Teacher has been transferred to another school
     */
    TRANSFERRED,
    
    /**
     * Teacher has left (resigned/terminated)
     */
    LEFT,
    
    /**
     * Teacher record has been soft-deleted
     */
    DELETED
}

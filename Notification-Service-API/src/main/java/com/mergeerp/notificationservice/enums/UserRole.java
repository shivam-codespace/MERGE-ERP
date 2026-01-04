package com.mergeerp.notificationservice.enums;

/**
 * User roles for role-based access control
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public enum UserRole {
    /**
     * Super administrator with full system access
     */
    SUPER_ADMIN,
    
    /**
     * School administrator with school-wide access
     */
    SCHOOL_ADMIN,
    
    /**
     * Teacher with class-level access
     */
    TEACHER,
    
    /**
     * Student with personal access only
     */
    STUDENT,
    
    /**
     * Parent with child-related access
     */
    PARENT
}

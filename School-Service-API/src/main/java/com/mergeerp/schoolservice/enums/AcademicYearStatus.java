package com.mergeerp.schoolservice.enums;

/**
 * Academic Year Status Enum
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public enum AcademicYearStatus {
    /**
     * Academic year is currently active
     * Business Rule: Only ONE academic year can be ACTIVE per school
     */
    ACTIVE,
    
    /**
     * Academic year is inactive (past or future)
     */
    INACTIVE,
    
    /**
     * Academic year is archived (completed)
     */
    ARCHIVED
}

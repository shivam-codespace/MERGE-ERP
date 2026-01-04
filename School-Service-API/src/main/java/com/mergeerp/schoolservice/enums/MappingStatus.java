package com.mergeerp.schoolservice.enums;

/**
 * Mapping Status Enum
 * Used for School Admin Mapping
 * 
 * @author MergeERP Team
 * @version 1.0
 */
public enum MappingStatus {
    /**
     * Mapping is currently active
     * Business Rule: Only ONE active mapping per school
     */
    ACTIVE,
    
    /**
     * Mapping is inactive/deactivated
     */
    INACTIVE
}

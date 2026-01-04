package com.mergeerp.parentservice.dto;

import com.mergeerp.parentservice.enums.MappingType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for mapping a parent to a student
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MapParentStudentRequest {
    
    /**
     * Student ID to map to parent (required)
     */
    @NotNull(message = "Student ID is required")
    private UUID studentId;
    
    /**
     * Type of relationship (FATHER, MOTHER, GUARDIAN) (required)
     */
    @NotNull(message = "Mapping type is required")
    private MappingType mappingType;
    
    /**
     * Additional description of the relationship (optional)
     */
    @Size(max = 255, message = "Relationship description must not exceed 255 characters")
    private String relationshipDescription;
}

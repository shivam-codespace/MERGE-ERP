package com.mergeerp.schoolservice.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for updating a section
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSectionRequest {
    
    @Size(min = 1, max = 10, message = "Section name must be between 1 and 10 characters")
    private String sectionName;
    
    private UUID inChargeTeacherId;
    
    @Positive(message = "Capacity must be positive")
    private Integer capacity;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}

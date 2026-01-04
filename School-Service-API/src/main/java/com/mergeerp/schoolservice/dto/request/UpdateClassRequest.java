package com.mergeerp.schoolservice.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating a class
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateClassRequest {
    
    @Size(min = 1, max = 50, message = "Class name must be between 1 and 50 characters")
    private String className;
    
    @Positive(message = "Order index must be positive")
    private Integer orderIndex;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}

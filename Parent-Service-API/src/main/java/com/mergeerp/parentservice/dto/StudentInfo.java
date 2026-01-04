package com.mergeerp.parentservice.dto;

import com.mergeerp.parentservice.enums.MappingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for student information in parent-student mapping
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentInfo {
    
    private UUID studentId;
    private String studentName;
    private String studentEmail;
    private MappingType mappingType;
    private String relationshipDescription;
    private Boolean isActive;
    private LocalDateTime mappedAt;
}

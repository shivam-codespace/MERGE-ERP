package com.mergeerp.utilsservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class ResultGenerationRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotNull(message = "Exam ID is required")
    private UUID examId;
    
    private UUID studentId; // For single student
    
    private UUID classId; // For bulk generation
    
    private String section;
    
    private List<UUID> studentIds; // For specific students
    
    private Boolean includeGrades = true;
    
    private Boolean includeRemarks = true;
    
    private Boolean includeComparison = false; // Compare with previous term
    
    private UUID previousExamId; // For comparison
    
    private Boolean includeGraphs = false;
    
    private Boolean includeQRCode = true;
}

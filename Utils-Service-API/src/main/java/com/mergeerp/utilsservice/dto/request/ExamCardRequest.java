package com.mergeerp.utilsservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class ExamCardRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotNull(message = "Exam ID is required")
    private UUID examId;
    
    private UUID studentId; // If null, generate for all students in class
    
    private UUID classId; // Required if studentId is null
    
    private String section;
    
    private Boolean includeQRCode = true;
    
    private Boolean includeBarcode = true;
    
    private Boolean includePhoto = true;
    
    private List<UUID> studentIds; // For bulk generation
}

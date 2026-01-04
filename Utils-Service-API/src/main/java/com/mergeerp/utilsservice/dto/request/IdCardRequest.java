package com.mergeerp.utilsservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class IdCardRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    private UUID studentId; // For single student
    
    private UUID classId; // For bulk generation by class
    
    private String section;
    
    private List<UUID> studentIds; // For specific students
    
    private Boolean includePhoto = true;
    
    private Boolean includeQRCode = true;
    
    private Boolean includeBarcode = true;
    
    private String academicYear;
    
    private String cardType = "STUDENT"; // STUDENT, TEACHER, STAFF
}

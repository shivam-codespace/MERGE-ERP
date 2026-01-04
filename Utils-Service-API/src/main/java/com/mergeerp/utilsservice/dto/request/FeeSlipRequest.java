package com.mergeerp.utilsservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class FeeSlipRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotNull(message = "Student ID is required")
    private UUID studentId;
    
    private UUID feeStructureId;
    
    private String academicYear;
    
    private String month; // For monthly fees
    
    private Boolean includePendingFees = true;
    
    private Boolean includeLateFees = false;
    
    private Boolean includeQRCode = true;
    
    private String format = "PDF"; // PDF or EXCEL
    
    private List<UUID> studentIds; // For bulk generation
}

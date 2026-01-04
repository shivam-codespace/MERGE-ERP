package com.mergeerp.utilsservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class AttendanceExportRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    private UUID studentId; // For individual student
    
    private UUID classId; // For entire class
    
    private String section;
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    private LocalDate endDate;
    
    @NotBlank(message = "Format is required")
    private String format; // PDF or EXCEL
    
    private Boolean includePercentage = true;
    
    private Boolean includeCharts = false;
    
    private Boolean includeRemarks = true;
}

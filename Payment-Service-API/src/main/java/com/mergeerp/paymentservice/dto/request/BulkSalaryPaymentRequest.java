package com.mergeerp.paymentservice.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

/**
 * Bulk Salary Payment Request DTO
 * Request body for processing multiple employee salaries
 */
public class BulkSalaryPaymentRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotEmpty(message = "Employee IDs list cannot be empty")
    private List<UUID> employeeIds;
    
    @NotNull(message = "Month is required")
    private Integer month;
    
    @NotNull(message = "Year is required")
    private Integer year;
    
    // Constructors
    public BulkSalaryPaymentRequest() {}
    
    // Getters and Setters
    public UUID getSchoolId() { return schoolId; }
    public void setSchoolId(UUID schoolId) { this.schoolId = schoolId; }
    
    public List<UUID> getEmployeeIds() { return employeeIds; }
    public void setEmployeeIds(List<UUID> employeeIds) { this.employeeIds = employeeIds; }
    
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
}

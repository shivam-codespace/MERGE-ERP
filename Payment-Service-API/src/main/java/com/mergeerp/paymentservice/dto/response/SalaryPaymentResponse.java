package com.mergeerp.paymentservice.dto.response;

import com.mergeerp.paymentservice.enums.SalaryStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Salary Payment Response DTO
 * Response for salary payment operations
 */
public class SalaryPaymentResponse {
    
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private Integer month;
    private Integer year;
    private BigDecimal netSalary;
    private SalaryStatus status;
    private LocalDateTime paidDate;
    private String salarySlipUrl;
    
    // Constructors
    public SalaryPaymentResponse() {}
    
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    
    public BigDecimal getNetSalary() { return netSalary; }
    public void setNetSalary(BigDecimal netSalary) { this.netSalary = netSalary; }
    
    public SalaryStatus getStatus() { return status; }
    public void setStatus(SalaryStatus status) { this.status = status; }
    
    public LocalDateTime getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDateTime paidDate) { this.paidDate = paidDate; }
    
    public String getSalarySlipUrl() { return salarySlipUrl; }
    public void setSalarySlipUrl(String salarySlipUrl) { this.salarySlipUrl = salarySlipUrl; }
}

package com.mergeerp.paymentservice.entity;

import com.mergeerp.paymentservice.enums.SalaryStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Salary Payment Entity
 * Stores employee salary payment records
 */
@Entity
@Table(name = "salary_payments", indexes = {
    @Index(name = "idx_employee_id", columnList = "employeeId"),
    @Index(name = "idx_school_id", columnList = "schoolId"),
    @Index(name = "idx_month_year", columnList = "month, year"),
    @Index(name = "idx_status", columnList = "status")
})
public class SalaryPayment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private UUID schoolId;
    
    @Column(nullable = false)
    private UUID employeeId;
    
    private String employeeName;
    private String employeeCode;
    
    @Column(nullable = false)
    private Integer month; // 1-12
    
    @Column(nullable = false)
    private Integer year;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basicSalary;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal allowances;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal deductions;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal netSalary;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SalaryStatus status;
    
    private UUID transactionId; // Link to payment transaction
    
    private LocalDateTime paidDate;
    private String paidBy; // Admin user who processed payment
    
    private String salarySlipUrl; // URL to generated salary slip
    private String remarks;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Constructors
    public SalaryPayment() {
        this.createdAt = LocalDateTime.now();
        this.status = SalaryStatus.UNPAID;
    }
    
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public UUID getSchoolId() { return schoolId; }
    public void setSchoolId(UUID schoolId) { this.schoolId = schoolId; }
    
    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    
    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    
    public BigDecimal getBasicSalary() { return basicSalary; }
    public void setBasicSalary(BigDecimal basicSalary) { this.basicSalary = basicSalary; }
    
    public BigDecimal getAllowances() { return allowances; }
    public void setAllowances(BigDecimal allowances) { this.allowances = allowances; }
    
    public BigDecimal getDeductions() { return deductions; }
    public void setDeductions(BigDecimal deductions) { this.deductions = deductions; }
    
    public BigDecimal getNetSalary() { return netSalary; }
    public void setNetSalary(BigDecimal netSalary) { this.netSalary = netSalary; }
    
    public SalaryStatus getStatus() { return status; }
    public void setStatus(SalaryStatus status) { this.status = status; }
    
    public UUID getTransactionId() { return transactionId; }
    public void setTransactionId(UUID transactionId) { this.transactionId = transactionId; }
    
    public LocalDateTime getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDateTime paidDate) { this.paidDate = paidDate; }
    
    public String getPaidBy() { return paidBy; }
    public void setPaidBy(String paidBy) { this.paidBy = paidBy; }
    
    public String getSalarySlipUrl() { return salarySlipUrl; }
    public void setSalarySlipUrl(String salarySlipUrl) { this.salarySlipUrl = salarySlipUrl; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

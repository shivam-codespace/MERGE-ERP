package com.mergeerp.paymentservice.dto.request;

import com.mergeerp.paymentservice.enums.SubscriptionPlanType;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Subscription Order Request DTO
 * Request body for creating subscription payment order
 */
public class SubscriptionOrderRequest {
    
    @NotNull(message = "School ID is required")
    private UUID schoolId;
    
    @NotNull(message = "Plan type is required")
    private SubscriptionPlanType planType;
    
    @NotNull(message = "Plan amount is required")
    private BigDecimal planAmount;
    
    private Integer durationMonths; // Duration in months
    private String currency = "INR";
    
    // Constructors
    public SubscriptionOrderRequest() {}
    
    // Getters and Setters
    public UUID getSchoolId() { return schoolId; }
    public void setSchoolId(UUID schoolId) { this.schoolId = schoolId; }
    
    public SubscriptionPlanType getPlanType() { return planType; }
    public void setPlanType(SubscriptionPlanType planType) { this.planType = planType; }
    
    public BigDecimal getPlanAmount() { return planAmount; }
    public void setPlanAmount(BigDecimal planAmount) { this.planAmount = planAmount; }
    
    public Integer getDurationMonths() { return durationMonths; }
    public void setDurationMonths(Integer durationMonths) { this.durationMonths = durationMonths; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}

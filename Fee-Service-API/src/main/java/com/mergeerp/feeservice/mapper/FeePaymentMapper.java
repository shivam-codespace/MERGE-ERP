package com.mergeerp.feeservice.mapper;

import com.mergeerp.feeservice.dto.FeePaymentRequest;
import com.mergeerp.feeservice.dto.FeePaymentResponse;
import com.mergeerp.feeservice.entity.FeePayment;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FeePaymentMapper {
    
    FeePayment toEntity(FeePaymentRequest request);
    
    FeePaymentResponse toResponse(FeePayment entity);
}

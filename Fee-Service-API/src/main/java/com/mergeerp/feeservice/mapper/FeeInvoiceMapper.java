package com.mergeerp.feeservice.mapper;

import com.mergeerp.feeservice.dto.FeeInvoiceGenerateRequest;
import com.mergeerp.feeservice.dto.FeeInvoiceResponse;
import com.mergeerp.feeservice.entity.FeeInvoice;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FeeInvoiceMapper {
    
    FeeInvoice toEntity(FeeInvoiceGenerateRequest request);
    
    FeeInvoiceResponse toResponse(FeeInvoice entity);
}

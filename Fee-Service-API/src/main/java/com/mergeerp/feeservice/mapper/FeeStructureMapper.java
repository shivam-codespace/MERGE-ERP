package com.mergeerp.feeservice.mapper;

import com.mergeerp.feeservice.dto.FeeStructureCreateRequest;
import com.mergeerp.feeservice.dto.FeeStructureResponse;
import com.mergeerp.feeservice.dto.FeeStructureUpdateRequest;
import com.mergeerp.feeservice.entity.FeeStructure;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FeeStructureMapper {
    
    FeeStructure toEntity(FeeStructureCreateRequest request);
    
    FeeStructureResponse toResponse(FeeStructure entity);
    
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(FeeStructureUpdateRequest request, @MappingTarget FeeStructure entity);
}

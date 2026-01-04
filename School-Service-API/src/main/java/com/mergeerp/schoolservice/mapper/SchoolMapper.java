package com.mergeerp.schoolservice.mapper;

import com.mergeerp.schoolservice.dto.request.SchoolCreateRequest;
import com.mergeerp.schoolservice.dto.request.SchoolUpdateRequest;
import com.mergeerp.schoolservice.dto.response.SchoolResponse;
import com.mergeerp.schoolservice.entity.School;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SchoolMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "schoolCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "adminId", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    School toEntity(SchoolCreateRequest request);

    @Mapping(target = "adminName", ignore = true)
    SchoolResponse toResponse(School school);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "schoolCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "adminId", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(SchoolUpdateRequest request, @MappingTarget School school);
}

package com.mergeerp.teacherservice.mapper;

import com.mergeerp.teacherservice.dto.request.TeacherCreateRequest;
import com.mergeerp.teacherservice.dto.request.TeacherUpdateRequest;
import com.mergeerp.teacherservice.dto.response.TeacherResponse;
import com.mergeerp.teacherservice.entity.Teacher;
import org.mapstruct.*;

/**
 * Teacher Mapper - Complete with all field mappings
 * 
 * @author MergeERP Team
 * @version 2.0
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TeacherMapper {

    /**
     * Map create request to entity
     * Ignores system-generated fields
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "employeeId", ignore = true)
    @Mapping(target = "teacherCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "classMappings", ignore = true)
    @Mapping(target = "subjectMappings", ignore = true)
    @Mapping(target = "statusHistory", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "exitDate", ignore = true)
    Teacher toEntity(TeacherCreateRequest request);

    /**
     * Map entity to response
     * Includes computed fields like fullName and age
     */
    @Mapping(target = "fullName", expression = "java(teacher.getFullName())")
    @Mapping(target = "age", expression = "java(teacher.getAge())")
    @Mapping(target = "schoolName", ignore = true)
    TeacherResponse toResponse(Teacher teacher);

    /**
     * Update entity from request
     * Only updates non-null fields
     * Ignores system fields and immutable fields
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "employeeId", ignore = true)
    @Mapping(target = "teacherCode", ignore = true)
    @Mapping(target = "schoolId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "joinDate", ignore = true)
    @Mapping(target = "classMappings", ignore = true)
    @Mapping(target = "subjectMappings", ignore = true)
    @Mapping(target = "statusHistory", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    void updateEntityFromRequest(TeacherUpdateRequest request, @MappingTarget Teacher teacher);
}

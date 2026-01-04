package com.mergeerp.gradesservice.mapper;

import com.mergeerp.gradesservice.dto.GradeCreateRequest;
import com.mergeerp.gradesservice.dto.GradeResponse;
import com.mergeerp.gradesservice.entity.Grade;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface GradeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "percentage", ignore = true)
    @Mapping(target = "gradeValue", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    Grade toEntity(GradeCreateRequest request);

    @Mapping(target = "status", expression = "java(grade.getStatus().name())")
    GradeResponse toResponse(Grade grade);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "studentId", ignore = true)
    @Mapping(target = "examId", ignore = true)
    @Mapping(target = "subjectId", ignore = true)
    @Mapping(target = "teacherId", ignore = true)
    @Mapping(target = "schoolId", ignore = true)
    @Mapping(target = "percentage", ignore = true)
    @Mapping(target = "gradeValue", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    void updateEntityFromRequest(com.mergeerp.gradesservice.dto.GradeUpdateRequest request, @MappingTarget Grade grade);
}

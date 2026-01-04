package com.mergeerp.schoolservice.dto.response;

import com.mergeerp.schoolservice.enums.SchoolStatus;
import com.mergeerp.schoolservice.enums.SchoolType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for school with complete hierarchy (academic years, classes, sections)
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolDetailsWithHierarchyResponse {
    
    // School basic info
    private UUID id;
    private String schoolName;
    private String schoolCode;
    private SchoolType schoolType;
    private String board;
    private String medium;
    private String stream;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String contactNumber;
    private String email;
    private String principalName;
    private String website;
    private Integer establishedYear;
    private SchoolStatus status;
    private UUID createdBy;
    private UUID updatedBy;
    private Instant createdAt;
    private Instant updatedAt;
    
    // Hierarchy
    private SchoolAdminMappingResponse activeAdmin;
    private List<AcademicYearWithClassesResponse> academicYears;
    
    /**
     * Nested DTO for academic year with classes
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AcademicYearWithClassesResponse {
        private UUID id;
        private String name;
        private String status;
        private List<ClassWithSectionsResponse> classes;
    }
    
    /**
     * Nested DTO for class with sections
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ClassWithSectionsResponse {
        private UUID id;
        private String className;
        private Integer orderIndex;
        private String status;
        private List<SectionResponse> sections;
    }
}

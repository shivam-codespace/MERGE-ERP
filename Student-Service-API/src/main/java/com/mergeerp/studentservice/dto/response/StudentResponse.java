package com.mergeerp.studentservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Student response")
public class StudentResponse {

    @Schema(description = "Student ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "User profile ID", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID userId;

    @Schema(description = "Enrollment number", example = "STU2024001")
    private String enrollmentNumber;

    @Schema(description = "Class ID", example = "550e8400-e29b-41d4-a716-446655440002")
    private UUID classId;

    @Schema(description = "Section ID", example = "550e8400-e29b-41d4-a716-446655440003")
    private UUID sectionId;

    @Schema(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440004")
    private UUID schoolId;

    @Schema(description = "Roll number", example = "001")
    private String rollNumber;

    @Schema(description = "Guardian ID", example = "550e8400-e29b-41d4-a716-446655440005")
    private UUID guardianId;

    @Schema(description = "Admission date", example = "2024-04-01")
    private LocalDate admissionDate;

    @Schema(description = "Academic year", example = "2024-2025")
    private String academicYear;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;

    // Nested user information
    @Schema(description = "Student full name", example = "John Doe")
    private String fullName;

    @Schema(description = "Student email", example = "john.doe@student.greenwood.edu")
    private String email;

    @Schema(description = "Student phone", example = "+1234567890")
    private String phone;

    @Schema(description = "Class name", example = "Class 10-A")
    private String className;

    // Guardian basic info
    @Schema(description = "Guardian name", example = "Jane Doe")
    private String guardianName;

    @Schema(description = "Guardian phone", example = "+1234567891")
    private String guardianPhone;
}

package com.mergeerp.teacherservice.dto.response;

import com.mergeerp.teacherservice.enums.*;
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
@Schema(description = "Teacher response - Complete with all fields")
public class TeacherResponse {

    // ========== System References ==========
    @Schema(description = "Teacher ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "User ID", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID userId;

    @Schema(description = "Employee ID", example = "EMP202400001")
    private String employeeId;

    @Schema(description = "Teacher code", example = "TCH202400001")
    private String teacherCode;

    // ========== Personal Information ==========
    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Middle name", example = "Michael")
    private String middleName;

    @Schema(description = "Last name", example = "Doe")
    private String lastName;

    @Schema(description = "Full name", example = "John Michael Doe")
    private String fullName;

    @Schema(description = "Date of birth", example = "1985-05-15")
    private LocalDate dob;

    @Schema(description = "Age", example = "39")
    private Integer age;

    @Schema(description = "Gender", example = "MALE")
    private Gender gender;

    @Schema(description = "Blood group", example = "O_POSITIVE")
    private BloodGroup bloodGroup;

    @Schema(description = "Marital status", example = "MARRIED")
    private MaritalStatus maritalStatus;

    @Schema(description = "Nationality", example = "Indian")
    private String nationality;

    @Schema(description = "Religion", example = "Hindu")
    private String religion;

    // ========== Contact Information ==========
    @Schema(description = "Email", example = "john.doe@school.com")
    private String email;

    @Schema(description = "Phone", example = "+1234567890")
    private String phone;

    @Schema(description = "Alternate phone", example = "+1234567891")
    private String alternatePhone;

    @Schema(description = "Emergency contact name", example = "Jane Doe")
    private String emergencyContactName;

    @Schema(description = "Emergency contact phone", example = "+1234567892")
    private String emergencyContactPhone;

    @Schema(description = "Emergency contact relation", example = "Spouse")
    private String emergencyContactRelation;

    // ========== Address Information ==========
    @Schema(description = "Address", example = "123 Main Street")
    private String address;

    @Schema(description = "City", example = "Mumbai")
    private String city;

    @Schema(description = "State", example = "Maharashtra")
    private String state;

    @Schema(description = "Pincode", example = "400001")
    private String pincode;

    @Schema(description = "Country", example = "India")
    private String country;

    // ========== Identity Information ==========
    @Schema(description = "Aadhar number", example = "123456789012")
    private String aadharNumber;

    @Schema(description = "PAN number", example = "ABCDE1234F")
    private String panNumber;

    // ========== Employment Information ==========
    @Schema(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440002")
    private UUID schoolId;

    @Schema(description = "School name", example = "Greenwood High School")
    private String schoolName;

    @Schema(description = "Employment type", example = "FULL_TIME")
    private EmploymentType employmentType;

    @Schema(description = "Designation", example = "Senior Teacher")
    private String designation;

    @Schema(description = "Department", example = "Science")
    private String department;

    @Schema(description = "Join date", example = "2024-01-15")
    private LocalDate joinDate;

    @Schema(description = "Exit date", example = "2025-12-31")
    private LocalDate exitDate;

    @Schema(description = "Status", example = "ACTIVE")
    private TeacherStatus status;

    // ========== Academic Information ==========
    @Schema(description = "Subject specialization", example = "Mathematics, Physics")
    private String subjectSpecialization;

    @Schema(description = "Highest qualification", example = "M.Sc. in Mathematics")
    private String highestQualification;

    @Schema(description = "Total experience years", example = "10")
    private Integer totalExperienceYears;

    // ========== Bank Information ==========
    @Schema(description = "Bank name", example = "State Bank of India")
    private String bankName;

    @Schema(description = "Account number", example = "1234567890")
    private String accountNumber;

    @Schema(description = "IFSC code", example = "SBIN0001234")
    private String ifscCode;

    // ========== Additional Information ==========
    @Schema(description = "Profile image URL", example = "https://example.com/profile.jpg")
    private String profileImageUrl;

    @Schema(description = "Remarks", example = "Excellent teacher with great communication skills")
    private String remarks;

    // ========== Audit Fields ==========
    @Schema(description = "Created by admin ID", example = "550e8400-e29b-41d4-a716-446655440003")
    private UUID createdBy;

    @Schema(description = "Created timestamp")
    private Instant createdAt;

    @Schema(description = "Updated by admin ID", example = "550e8400-e29b-41d4-a716-446655440004")
    private UUID updatedBy;

    @Schema(description = "Updated timestamp")
    private Instant updatedAt;
}

package com.mergeerp.teacherservice.dto.request;

import com.mergeerp.teacherservice.enums.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Create teacher request - Complete with all fields")
public class TeacherCreateRequest {

    // ========== Personal Information ==========
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    @Schema(description = "Teacher first name", example = "John", required = true)
    private String firstName;

    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    @Schema(description = "Teacher middle name", example = "Michael")
    private String middleName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    @Schema(description = "Teacher last name", example = "Doe", required = true)
    private String lastName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @Schema(description = "Date of birth", example = "1985-05-15", required = true)
    private LocalDate dob;

    @NotNull(message = "Gender is required")
    @Schema(description = "Teacher gender", example = "MALE", required = true)
    private Gender gender;

    @Schema(description = "Blood group", example = "O_POSITIVE")
    private BloodGroup bloodGroup;

    @Schema(description = "Marital status", example = "MARRIED")
    private MaritalStatus maritalStatus;

    @Size(max = 50, message = "Nationality must not exceed 50 characters")
    @Schema(description = "Nationality", example = "Indian")
    private String nationality;

    @Size(max = 50, message = "Religion must not exceed 50 characters")
    @Schema(description = "Religion", example = "Hindu")
    private String religion;

    // ========== Contact Information ==========
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(description = "Teacher email", example = "john.doe@school.com", required = true)
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone must be valid")
    @Schema(description = "Teacher phone", example = "+1234567890", required = true)
    private String phone;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Alternate phone must be valid")
    @Schema(description = "Alternate phone", example = "+1234567891")
    private String alternatePhone;

    @Size(max = 100, message = "Emergency contact name must not exceed 100 characters")
    @Schema(description = "Emergency contact name", example = "Jane Doe")
    private String emergencyContactName;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Emergency contact phone must be valid")
    @Schema(description = "Emergency contact phone", example = "+1234567892")
    private String emergencyContactPhone;

    @Size(max = 50, message = "Emergency contact relation must not exceed 50 characters")
    @Schema(description = "Emergency contact relation", example = "Spouse")
    private String emergencyContactRelation;

    // ========== Address Information ==========
    @Size(max = 200, message = "Address must not exceed 200 characters")
    @Schema(description = "Address", example = "123 Main Street")
    private String address;

    @Size(max = 100, message = "City must not exceed 100 characters")
    @Schema(description = "City", example = "Mumbai")
    private String city;

    @Size(max = 100, message = "State must not exceed 100 characters")
    @Schema(description = "State", example = "Maharashtra")
    private String state;

    @Size(max = 10, message = "Pincode must not exceed 10 characters")
    @Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be 6 digits")
    @Schema(description = "Pincode", example = "400001")
    private String pincode;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Schema(description = "Country", example = "India")
    private String country;

    // ========== Identity Information ==========
    @Size(min = 12, max = 12, message = "Aadhar number must be 12 digits")
    @Pattern(regexp = "^[0-9]{12}$", message = "Aadhar number must be 12 digits")
    @Schema(description = "Aadhar number", example = "123456789012")
    private String aadharNumber;

    @Size(min = 10, max = 10, message = "PAN number must be 10 characters")
    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = "PAN number must be valid format")
    @Schema(description = "PAN number", example = "ABCDE1234F")
    private String panNumber;

    // ========== Employment Information ==========
    @NotNull(message = "School ID is required")
    @Schema(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
    private UUID schoolId;

    @Schema(description = "Employment type", example = "FULL_TIME")
    private EmploymentType employmentType;

    @Size(max = 100, message = "Designation must not exceed 100 characters")
    @Schema(description = "Designation", example = "Senior Teacher")
    private String designation;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    @Schema(description = "Department", example = "Science")
    private String department;

    @Schema(description = "Join date", example = "2024-01-15")
    private LocalDate joinDate;

    // ========== Academic Information ==========
    @Size(max = 200, message = "Subject specialization must not exceed 200 characters")
    @Schema(description = "Subject specialization", example = "Mathematics, Physics")
    private String subjectSpecialization;

    @Size(max = 100, message = "Highest qualification must not exceed 100 characters")
    @Schema(description = "Highest qualification", example = "M.Sc. in Mathematics")
    private String highestQualification;

    @Min(value = 0, message = "Total experience years must be non-negative")
    @Max(value = 50, message = "Total experience years must not exceed 50")
    @Schema(description = "Total experience years", example = "10")
    private Integer totalExperienceYears;

    // ========== Bank Information ==========
    @Size(max = 100, message = "Bank name must not exceed 100 characters")
    @Schema(description = "Bank name", example = "State Bank of India")
    private String bankName;

    @Size(max = 50, message = "Account number must not exceed 50 characters")
    @Schema(description = "Account number", example = "1234567890")
    private String accountNumber;

    @Size(min = 11, max = 11, message = "IFSC code must be 11 characters")
    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "IFSC code must be valid format")
    @Schema(description = "IFSC code", example = "SBIN0001234")
    private String ifscCode;

    // ========== Additional Information ==========
    @Schema(description = "Profile image URL", example = "https://example.com/profile.jpg")
    private String profileImageUrl;

    @Size(max = 1000, message = "Remarks must not exceed 1000 characters")
    @Schema(description = "Remarks", example = "Excellent teacher with great communication skills")
    private String remarks;
}

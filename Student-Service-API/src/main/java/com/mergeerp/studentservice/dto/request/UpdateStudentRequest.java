package com.mergeerp.studentservice.dto.request;

import com.mergeerp.studentservice.enums.BloodGroup;
import com.mergeerp.studentservice.enums.Category;
import com.mergeerp.studentservice.enums.Gender;
import com.mergeerp.studentservice.enums.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Enhanced Update Student Request DTO
 * All fields are optional for partial updates
 * 
 * @author MergeERP Team
 * @version 2.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Update student request - all fields optional")
public class UpdateStudentRequest {

    // ========== Personal Information ==========
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    @Schema(description = "Student first name", example = "John")
    private String firstName;

    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    @Schema(description = "Student middle name", example = "Michael")
    private String middleName;

    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    @Schema(description = "Student last name", example = "Doe")
    private String lastName;

    @Past(message = "Date of birth must be in the past")
    @Schema(description = "Date of birth", example = "2010-05-15")
    private LocalDate dateOfBirth;

    @Schema(description = "Gender", example = "MALE")
    private Gender gender;

    @Schema(description = "Blood group", example = "A_POSITIVE")
    private BloodGroup bloodGroup;

    @Size(max = 50, message = "Nationality must not exceed 50 characters")
    @Schema(description = "Nationality", example = "Indian")
    private String nationality;

    @Size(max = 50, message = "Religion must not exceed 50 characters")
    @Schema(description = "Religion", example = "Hindu")
    private String religion;

    @Size(max = 50, message = "Caste must not exceed 50 characters")
    @Schema(description = "Caste", example = "General")
    private String caste;

    @Schema(description = "Category", example = "GENERAL")
    private Category category;

    @Size(max = 50, message = "Mother tongue must not exceed 50 characters")
    @Schema(description = "Mother tongue", example = "English")
    private String motherTongue;

    // ========== Contact Information ==========
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    @Schema(description = "Email address", example = "john.doe@student.school.edu")
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number format")
    @Schema(description = "Phone number", example = "+1234567890")
    private String phone;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid alternate phone number format")
    @Schema(description = "Alternate phone number", example = "+1234567891")
    private String alternatePhone;

    @Size(max = 100, message = "Emergency contact name must not exceed 100 characters")
    @Schema(description = "Emergency contact name", example = "Jane Doe")
    private String emergencyContactName;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid emergency contact phone format")
    @Schema(description = "Emergency contact phone", example = "+1234567892")
    private String emergencyContactPhone;

    @Size(max = 50, message = "Emergency contact relation must not exceed 50 characters")
    @Schema(description = "Emergency contact relation", example = "Mother")
    private String emergencyContactRelation;

    // ========== Identity Information ==========
    @Pattern(regexp = "^[0-9]{12}$", message = "Aadhar number must be 12 digits")
    @Schema(description = "Aadhar number", example = "123456789012")
    private String aadharNumber;

    @Size(max = 50, message = "Birth certificate number must not exceed 50 characters")
    @Schema(description = "Birth certificate number", example = "BC123456")
    private String birthCertificateNumber;

    // ========== Academic Information ==========
    @Schema(description = "Class ID", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID classId;

    @Schema(description = "Section ID", example = "550e8400-e29b-41d4-a716-446655440002")
    private UUID sectionId;

    @Pattern(regexp = "^[A-Z0-9]{1,10}$", message = "Roll number must be 1-10 alphanumeric characters")
    @Schema(description = "Roll number in class", example = "001")
    private String rollNumber;

    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Academic year must be in format YYYY-YYYY")
    @Schema(description = "Academic year", example = "2024-2025")
    private String academicYear;

    @Schema(description = "Student status", example = "ACTIVE")
    private StudentStatus status;

    // ========== Previous School Information ==========
    @Size(max = 200, message = "Previous school name must not exceed 200 characters")
    @Schema(description = "Previous school name", example = "ABC School")
    private String previousSchoolName;

    @Size(max = 50, message = "Previous class must not exceed 50 characters")
    @Schema(description = "Previous class", example = "Class 9")
    private String previousClass;

    @Size(max = 50, message = "TC number must not exceed 50 characters")
    @Schema(description = "Transfer certificate number", example = "TC123456")
    private String tcNumber;

    @Schema(description = "TC issue date", example = "2024-03-31")
    private LocalDate tcDate;

    @Size(max = 200, message = "TC issued by must not exceed 200 characters")
    @Schema(description = "TC issued by", example = "ABC School Principal")
    private String tcIssuedBy;

    // ========== Medical Information ==========
    @Size(max = 500, message = "Medical conditions must not exceed 500 characters")
    @Schema(description = "Medical conditions", example = "Asthma")
    private String medicalConditions;

    @Size(max = 500, message = "Allergies must not exceed 500 characters")
    @Schema(description = "Allergies", example = "Peanuts, Dust")
    private String allergies;

    @Size(max = 500, message = "Medications must not exceed 500 characters")
    @Schema(description = "Current medications", example = "Inhaler")
    private String medications;

    @Size(max = 100, message = "Doctor name must not exceed 100 characters")
    @Schema(description = "Doctor name", example = "Dr. Smith")
    private String doctorName;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid doctor phone format")
    @Schema(description = "Doctor phone", example = "+1234567893")
    private String doctorPhone;

    // ========== Transport Information ==========
    @Schema(description = "Transport required", example = "true")
    private Boolean transportRequired;

    @Schema(description = "Route ID", example = "550e8400-e29b-41d4-a716-446655440005")
    private UUID routeId;

    @Size(max = 200, message = "Pickup point must not exceed 200 characters")
    @Schema(description = "Pickup point", example = "Main Street Stop")
    private String pickupPoint;

    @Size(max = 200, message = "Drop point must not exceed 200 characters")
    @Schema(description = "Drop point", example = "Main Street Stop")
    private String dropPoint;

    // ========== Hostel Information ==========
    @Schema(description = "Hostel required", example = "false")
    private Boolean hostelRequired;

    @Schema(description = "Hostel ID", example = "550e8400-e29b-41d4-a716-446655440006")
    private UUID hostelId;

    @Size(max = 20, message = "Room number must not exceed 20 characters")
    @Schema(description = "Room number", example = "101")
    private String roomNumber;

    // ========== Fee Information ==========
    @Size(max = 50, message = "Fee category must not exceed 50 characters")
    @Schema(description = "Fee category", example = "Regular")
    private String feeCategory;

    @Size(max = 50, message = "Concession type must not exceed 50 characters")
    @Schema(description = "Concession type", example = "Sibling Discount")
    private String concessionType;

    @Min(value = 0, message = "Concession amount must be non-negative")
    @Schema(description = "Concession amount", example = "5000.00")
    private Double concessionAmount;

    @Min(value = 0, message = "Concession percentage must be non-negative")
    @Max(value = 100, message = "Concession percentage must not exceed 100")
    @Schema(description = "Concession percentage", example = "10.0")
    private Double concessionPercentage;

    // ========== Additional Information ==========
    @Size(max = 1000, message = "Remarks must not exceed 1000 characters")
    @Schema(description = "Additional remarks", example = "Good student")
    private String remarks;

    @Size(max = 500, message = "Photo URL must not exceed 500 characters")
    @Schema(description = "Photo URL", example = "https://example.com/photos/student.jpg")
    private String photoUrl;
}

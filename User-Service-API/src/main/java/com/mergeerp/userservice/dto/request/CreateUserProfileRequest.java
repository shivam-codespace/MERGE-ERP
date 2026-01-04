package com.mergeerp.userservice.dto.request;

import com.mergeerp.userservice.entity.Gender;
import com.mergeerp.userservice.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
@Schema(description = "Create user profile request")
public class CreateUserProfileRequest {

    @NotNull(message = "Auth user ID is required")
    @Schema(description = "Auth user ID from Auth-Service", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID authUserId;

    @Schema(description = "School ID (required except for SUPERADMIN)", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID schoolId;

    @NotNull(message = "Role is required")
    @Schema(description = "User role", example = "ADMIN")
    private UserRole role;

    @NotBlank(message = "First name is required")
    @Schema(description = "First name", example = "John")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Schema(description = "Last name", example = "Anderson")
    private String lastName;

    @Schema(description = "Middle name", example = "Michael")
    private String middleName;

    @Schema(description = "Gender", example = "MALE")
    private Gender gender;

    @Schema(description = "Date of birth", example = "1990-01-15")
    private LocalDate dob;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    @Schema(description = "Phone number", example = "9876543210")
    private String phone;

    @Pattern(regexp = "^[0-9]{10}$", message = "Alternate phone must be 10 digits")
    @Schema(description = "Alternate phone number", example = "9876543211")
    private String altPhone;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(description = "Email address", example = "john.anderson@greenwood.edu")
    private String email;

    @Schema(description = "Address", example = "123 Main Street")
    private String address;

    @Schema(description = "City", example = "Springfield")
    private String city;

    @Schema(description = "State", example = "Illinois")
    private String state;

    @Schema(description = "Country", example = "USA")
    private String country;

    @Schema(description = "Pincode", example = "62701")
    private String pincode;

    @Schema(description = "Avatar URL", example = "https://example.com/avatar.jpg")
    private String avatarUrl;
}

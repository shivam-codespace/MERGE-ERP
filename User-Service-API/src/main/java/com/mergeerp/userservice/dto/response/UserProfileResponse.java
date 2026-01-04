package com.mergeerp.userservice.dto.response;

import com.mergeerp.userservice.entity.Gender;
import com.mergeerp.userservice.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "User profile response")
public class UserProfileResponse {
    
    @Schema(description = "User ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;
    
    @Schema(description = "User email", example = "john.doe@greenwood.edu")
    private String email;
    
    @Schema(description = "User role", example = "TEACHER")
    private UserRole role;
    
    @Schema(description = "First name", example = "John")
    private String firstName;
    
    @Schema(description = "Last name", example = "Doe")
    private String lastName;
    
    @Schema(description = "Phone number", example = "+1234567890")
    private String phone;
    
    @Schema(description = "Date of birth", example = "1990-01-15")
    private LocalDate dateOfBirth;
    
    @Schema(description = "Gender", example = "MALE")
    private Gender gender;
    
    @Schema(description = "Address")
    private String address;
    
    @Schema(description = "City", example = "Springfield")
    private String city;
    
    @Schema(description = "State", example = "IL")
    private String state;
    
    @Schema(description = "Pincode", example = "62701")
    private String pincode;
    
    @Schema(description = "Avatar URL")
    private String avatarUrl;
    
    @Schema(description = "School ID")
    private UUID schoolId;
    
    @Schema(description = "Is active", example = "true")
    private Boolean isActive;
}

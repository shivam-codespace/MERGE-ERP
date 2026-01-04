package com.mergeerp.userservice.dto.request;

import com.mergeerp.userservice.entity.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Update user profile request")
public class UpdateUserProfileRequest {
    
    @Email(message = "Email must be valid")
    @Schema(description = "User email", example = "john.doe@greenwood.edu")
    private String email;
    
    @Schema(description = "First name", example = "John")
    private String firstName;
    
    @Schema(description = "Last name", example = "Doe")
    private String lastName;
    
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid")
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
}

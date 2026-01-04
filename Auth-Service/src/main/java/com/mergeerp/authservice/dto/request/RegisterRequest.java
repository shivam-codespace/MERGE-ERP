package com.mergeerp.authservice.dto.request;

import com.mergeerp.authservice.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User registration request")
public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(description = "User email address", example = "admin@greenwood.edu")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Schema(description = "User password (min 8 characters)", example = "password123")
    private String password;

    @NotBlank(message = "Confirm password is required")
    @Schema(description = "Password confirmation", example = "password123")
    private String confirmPassword;

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    @Schema(description = "User first name", example = "John")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    @Schema(description = "User last name", example = "Anderson")
    private String lastName;

    @NotNull(message = "Role is required")
    @Schema(description = "User role", example = "ADMIN")
    private UserRole role;

    @Schema(description = "School ID (optional, assigned by ADMIN)", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID schoolId;
}

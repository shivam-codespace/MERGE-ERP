package com.mergeerp.parentservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating an existing parent
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateParentRequest {
    
    /**
     * Parent's first name (optional for update)
     */
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    private String firstName;
    
    /**
     * Parent's last name (optional for update)
     */
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    private String lastName;
    
    /**
     * Parent's email address (optional for update, must be unique within school)
     */
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;
    
    /**
     * Parent's phone number (optional)
     */
    @Pattern(regexp = "^[+]?[0-9]{10,20}$", message = "Phone number must be valid (10-20 digits, optional + prefix)")
    private String phone;
    
    /**
     * Parent's gender (optional)
     */
    @Size(max = 10, message = "Gender must not exceed 10 characters")
    private String gender;
    
    /**
     * Parent's address (optional)
     */
    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;
}

package com.mergeerp.authservice.dto.response;

import com.mergeerp.authservice.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Current user information")
public class MeResponse {

    @Schema(description = "User ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "User email", example = "admin@greenwood.edu")
    private String email;

    @Schema(description = "User role", example = "ADMIN")
    private UserRole role;

    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Last name", example = "Anderson")
    private String lastName;

    @Schema(description = "Avatar URL", example = "https://ui-avatars.com/api/?name=John+Anderson")
    private String avatarUrl;

    @Schema(description = "School ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID schoolId;

    @Schema(description = "User permissions", example = "[\"dashboard:view\", \"students:view\"]")
    private List<String> permissions;

    @Schema(description = "Account active status", example = "true")
    private Boolean isActive;

    @Schema(description = "Email verified status", example = "true")
    private Boolean emailVerified;

    // ==========================================================
    //                     MANUAL BUILDER
    // ==========================================================

    private MeResponse(Builder builder) {
        this.id = builder.id;
        this.email = builder.email;
        this.role = builder.role;
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.avatarUrl = builder.avatarUrl;
        this.schoolId = builder.schoolId;
        this.permissions = builder.permissions;
        this.isActive = builder.isActive;
        this.emailVerified = builder.emailVerified;
    }

    public static class Builder {
        private UUID id;
        private String email;
        private UserRole role;
        private String firstName;
        private String lastName;
        private String avatarUrl;
        private UUID schoolId;
        private List<String> permissions;
        private Boolean isActive;
        private Boolean emailVerified;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder role(UserRole role) {
            this.role = role;
            return this;
        }

        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder avatarUrl(String avatarUrl) {
            this.avatarUrl = avatarUrl;
            return this;
        }

        public Builder schoolId(UUID schoolId) {
            this.schoolId = schoolId;
            return this;
        }

        public Builder permissions(List<String> permissions) {
            this.permissions = permissions;
            return this;
        }

        public Builder isActive(Boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public Builder emailVerified(Boolean emailVerified) {
            this.emailVerified = emailVerified;
            return this;
        }

        public MeResponse build() {
            return new MeResponse(this);
        }
    }
    
    // ---------------------------------------------------------
    //                 SETTER AND GETTER
    // ---------------------------------------------------------


	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public UserRole getRole() {
		return role;
	}

	public void setRole(UserRole role) {
		this.role = role;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getAvatarUrl() {
		return avatarUrl;
	}

	public void setAvatarUrl(String avatarUrl) {
		this.avatarUrl = avatarUrl;
	}

	public UUID getSchoolId() {
		return schoolId;
	}

	public void setSchoolId(UUID schoolId) {
		this.schoolId = schoolId;
	}

	public List<String> getPermissions() {
		return permissions;
	}

	public void setPermissions(List<String> permissions) {
		this.permissions = permissions;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Boolean getEmailVerified() {
		return emailVerified;
	}

	public void setEmailVerified(Boolean emailVerified) {
		this.emailVerified = emailVerified;
	}
    
    
    
}

package com.mergeerp.authservice.dto.response;

import com.mergeerp.authservice.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@Schema(description = "User information")
public class UserDto {

    @Schema(description = "User ID")
    private UUID id;

    @Schema(description = "User email")
    private String email;

    @Schema(description = "User role")
    private UserRole role;

    @Schema(description = "First name")
    private String firstName;

    @Schema(description = "Last name")
    private String lastName;

    @Schema(description = "Avatar URL")
    private String avatarUrl;

    @Schema(description = "School ID")
    private UUID schoolId;

    @Schema(description = "User permissions")
    private List<String> permissions;

    // ============================
    //   MANUAL ALL-ARGS CONSTRUCTOR
    // ============================
    public UserDto(
            UUID id,
            String email,
            UserRole role,
            String firstName,
            String lastName,
            String avatarUrl,
            UUID schoolId,
            List<String> permissions
    ) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.avatarUrl = avatarUrl;
        this.schoolId = schoolId;
        this.permissions = permissions;
    }

    // ============================
    //        MANUAL BUILDER
    // ============================
    public static class Builder {
        private UUID id;
        private String email;
        private UserRole role;
        private String firstName;
        private String lastName;
        private String avatarUrl;
        private UUID schoolId;
        private List<String> permissions;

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

        public UserDto build() {
            return new UserDto(
                    id,
                    email,
                    role,
                    firstName,
                    lastName,
                    avatarUrl,
                    schoolId,
                    permissions
            );
        }
    }

    public static Builder builder() {
        return new Builder();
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
    
    
}

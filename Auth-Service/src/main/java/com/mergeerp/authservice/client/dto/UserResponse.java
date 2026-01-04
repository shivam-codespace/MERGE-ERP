package com.mergeerp.authservice.client.dto;

import java.util.UUID;

public class UserResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private Boolean available;

    // ============================
    //        CONSTRUCTORS
    // ============================
    public UserResponse() {
    }

    public UserResponse(UUID id, String email, String firstName, String lastName, Boolean available) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.available = available;
    }

    // ============================
    //        GETTERS & SETTERS
    // ============================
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

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    // ============================
    //        MANUAL BUILDER
    // ============================
    public static class Builder {
        private UUID id;
        private String email;
        private String firstName;
        private String lastName;
        private Boolean available;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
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

        public Builder available(Boolean available) {
            this.available = available;
            return this;
        }

        public UserResponse build() {
            return new UserResponse(id, email, firstName, lastName, available);
        }
    }

    // Optional: Convenience method to get a builder
    public static Builder builder() {
        return new Builder();
    }
}

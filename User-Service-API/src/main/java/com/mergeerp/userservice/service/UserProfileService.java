package com.mergeerp.userservice.service;

import com.mergeerp.userservice.dto.request.CreateUserProfileRequest;
import com.mergeerp.userservice.dto.request.UpdateUserProfileRequest;
import com.mergeerp.userservice.dto.response.UserProfileResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserProfileService {
    UserProfileResponse createUserProfile(CreateUserProfileRequest request);
    UserProfileResponse getUserProfile(UUID id);
    UserProfileResponse getUserProfileByEmail(String email);
    Page<UserProfileResponse> getAllUserProfiles(Pageable pageable);
    UserProfileResponse updateUserProfile(UUID id, UpdateUserProfileRequest request);
    void deleteUserProfile(UUID id);
    Page<UserProfileResponse> searchUserProfiles(String search, Pageable pageable);
}

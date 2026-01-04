package com.mergeerp.userservice.service.impl;

import com.mergeerp.userservice.dto.request.CreateUserProfileRequest;
import com.mergeerp.userservice.dto.request.UpdateUserProfileRequest;
import com.mergeerp.userservice.dto.response.UserProfileResponse;
import com.mergeerp.userservice.entity.UserProfile;
import com.mergeerp.userservice.exception.ResourceAlreadyExistsException;
import com.mergeerp.userservice.exception.ResourceNotFoundException;
import com.mergeerp.userservice.repository.UserProfileRepository;
import com.mergeerp.userservice.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository userProfileRepository;

    @Override
    @Transactional
    public UserProfileResponse createUserProfile(CreateUserProfileRequest request) {
        log.info("Creating user profile for email: {}", request.getEmail());
        
        if (userProfileRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("User profile with email " + request.getEmail() + " already exists");
        }
        
        UserProfile userProfile = UserProfile.builder()
                .authUserId(request.getAuthUserId())
                .schoolId(request.getSchoolId())
                .role(request.getRole())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .middleName(request.getMiddleName())
                .gender(request.getGender())
                .dateOfBirth(request.getDob())
                .phone(request.getPhone())
                .altPhone(request.getAltPhone())
                .email(request.getEmail())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .pincode(request.getPincode())
                .avatarUrl(request.getAvatarUrl())
                .isActive(true)
                .build();
        
        UserProfile savedProfile = userProfileRepository.save(userProfile);
        log.info("User profile created successfully with ID: {}", savedProfile.getId());
        
        return mapToResponse(savedProfile);
    }

    @Override
    public UserProfileResponse getUserProfile(UUID id) {
        log.info("Fetching user profile with ID: {}", id);
        UserProfile userProfile = userProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with ID: " + id));
        return mapToResponse(userProfile);
    }

    @Override
    public UserProfileResponse getUserProfileByEmail(String email) {
        log.info("Fetching user profile by email: {}", email);
        UserProfile userProfile = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with email: " + email));
        return mapToResponse(userProfile);
    }

    @Override
    public Page<UserProfileResponse> getAllUserProfiles(Pageable pageable) {
        log.info("Fetching all user profiles with pagination");
        return userProfileRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public UserProfileResponse updateUserProfile(UUID id, UpdateUserProfileRequest request) {
        log.info("Updating user profile with ID: {}", id);
        
        UserProfile userProfile = userProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found with ID: " + id));
        
        if (request.getEmail() != null && !request.getEmail().equals(userProfile.getEmail())) {
            if (userProfileRepository.existsByEmail(request.getEmail())) {
                throw new ResourceAlreadyExistsException("Email already in use");
            }
            userProfile.setEmail(request.getEmail());
        }
        
        if (request.getFirstName() != null) userProfile.setFirstName(request.getFirstName());
        if (request.getLastName() != null) userProfile.setLastName(request.getLastName());
        if (request.getPhone() != null) userProfile.setPhone(request.getPhone());
        if (request.getDateOfBirth() != null) userProfile.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender() != null) userProfile.setGender(request.getGender());
        if (request.getAddress() != null) userProfile.setAddress(request.getAddress());
        if (request.getCity() != null) userProfile.setCity(request.getCity());
        if (request.getState() != null) userProfile.setState(request.getState());
        if (request.getPincode() != null) userProfile.setPincode(request.getPincode());
        if (request.getAvatarUrl() != null) userProfile.setAvatarUrl(request.getAvatarUrl());
        
        UserProfile updatedProfile = userProfileRepository.save(userProfile);
        log.info("User profile updated successfully");
        
        return mapToResponse(updatedProfile);
    }

    @Override
    @Transactional
    public void deleteUserProfile(UUID id) {
        log.info("Deleting user profile with ID: {}", id);
        
        if (!userProfileRepository.existsById(id)) {
            throw new ResourceNotFoundException("User profile not found with ID: " + id);
        }
        
        userProfileRepository.deleteById(id);
        log.info("User profile deleted successfully");
    }

    @Override
    public Page<UserProfileResponse> searchUserProfiles(String search, Pageable pageable) {
        log.info("Searching user profiles with query: {}", search);
        return userProfileRepository.searchByNameOrEmail(search, pageable).map(this::mapToResponse);
    }

    private UserProfileResponse mapToResponse(UserProfile userProfile) {
        return UserProfileResponse.builder()
                .id(userProfile.getId())
                .email(userProfile.getEmail())
                .role(userProfile.getRole())
                .firstName(userProfile.getFirstName())
                .lastName(userProfile.getLastName())
                .phone(userProfile.getPhone())
                .dateOfBirth(userProfile.getDateOfBirth())
                .gender(userProfile.getGender())
                .address(userProfile.getAddress())
                .city(userProfile.getCity())
                .state(userProfile.getState())
                .pincode(userProfile.getPincode())
                .avatarUrl(userProfile.getAvatarUrl())
                .schoolId(userProfile.getSchoolId())
                .isActive(userProfile.getIsActive())
                .build();
    }
}

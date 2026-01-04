package com.mergeerp.userservice.repository;

import com.mergeerp.userservice.entity.UserProfile;
import com.mergeerp.userservice.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    
    Optional<UserProfile> findByAuthUserId(UUID authUserId);
    
    Optional<UserProfile> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    boolean existsByAuthUserId(UUID authUserId);
    
    Page<UserProfile> findAllBySchoolId(UUID schoolId, Pageable pageable);
    
    Page<UserProfile> findAllByRole(UserRole role, Pageable pageable);
    
    Page<UserProfile> findAllBySchoolIdAndRole(UUID schoolId, UserRole role, Pageable pageable);
    
    @Query("SELECT u FROM UserProfile u WHERE " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<UserProfile> searchByNameOrEmail(@Param("search") String search, Pageable pageable);
}

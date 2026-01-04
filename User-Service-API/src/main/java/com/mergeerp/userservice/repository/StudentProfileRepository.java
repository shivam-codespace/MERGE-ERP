package com.mergeerp.userservice.repository;

import com.mergeerp.userservice.entity.StudentProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {
    
    Optional<StudentProfile> findByUserId(UUID userId);
    
    Optional<StudentProfile> findByEnrollmentNumber(String enrollmentNumber);
    
    boolean existsByEnrollmentNumber(String enrollmentNumber);
    
    Page<StudentProfile> findAllByClassId(UUID classId, Pageable pageable);
    
    Page<StudentProfile> findAllByGuardianId(UUID guardianId, Pageable pageable);
}

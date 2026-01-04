package com.mergeerp.userservice.repository;

import com.mergeerp.userservice.entity.TeacherProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeacherProfileRepository extends JpaRepository<TeacherProfile, UUID> {
    
    Optional<TeacherProfile> findByUserId(UUID userId);
    
    Optional<TeacherProfile> findByEmployeeCode(String employeeCode);
    
    boolean existsByEmployeeCode(String employeeCode);
    
    Optional<TeacherProfile> findByClassTeacherOf(UUID classId);
}

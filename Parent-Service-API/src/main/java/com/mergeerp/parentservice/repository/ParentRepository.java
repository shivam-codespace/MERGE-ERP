package com.mergeerp.parentservice.repository;

import com.mergeerp.parentservice.entity.Parent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ParentRepository extends JpaRepository<Parent, UUID> {
    
    Optional<Parent> findByEmail(String email);
    
    boolean existsByEmailAndSchoolId(String email, UUID schoolId);
    
    List<Parent> findAllBySchoolId(UUID schoolId);
    
    Page<Parent> findAllBySchoolId(UUID schoolId, Pageable pageable);
    
    @Query("SELECT p FROM Parent p WHERE :studentId MEMBER OF p.studentIds")
    List<Parent> findAllByStudentId(@Param("studentId") UUID studentId);
    
    @Query("SELECT p FROM Parent p WHERE :studentId MEMBER OF p.studentIds AND p.schoolId = :schoolId")
    List<Parent> findAllByStudentIdAndSchoolId(@Param("studentId") UUID studentId, @Param("schoolId") UUID schoolId);
    
    @Query("SELECT p FROM Parent p WHERE p.schoolId = :schoolId " +
           "AND (:name IS NULL OR LOWER(CONCAT(p.firstName, ' ', p.lastName)) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND (:email IS NULL OR LOWER(p.email) LIKE LOWER(CONCAT('%', :email, '%'))) " +
           "AND (:isActive IS NULL OR p.isActive = :isActive)")
    Page<Parent> searchParents(
        @Param("schoolId") UUID schoolId,
        @Param("name") String name,
        @Param("email") String email,
        @Param("isActive") Boolean isActive,
        Pageable pageable
    );
    
    @Query("SELECT p FROM Parent p WHERE p.schoolId = :schoolId " +
           "AND :studentId MEMBER OF p.studentIds")
    Page<Parent> findBySchoolIdAndStudentId(
        @Param("schoolId") UUID schoolId,
        @Param("studentId") UUID studentId,
        Pageable pageable
    );
    
    long countBySchoolId(UUID schoolId);
    
    long countBySchoolIdAndIsActive(UUID schoolId, Boolean isActive);
}

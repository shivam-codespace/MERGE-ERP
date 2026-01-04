package com.mergeerp.teacherservice.repository;

import com.mergeerp.teacherservice.entity.TeacherSubjectMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TeacherSubjectMapping entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface TeacherSubjectMappingRepository extends JpaRepository<TeacherSubjectMapping, UUID> {

    /**
     * Find all subject mappings for a teacher
     */
    List<TeacherSubjectMapping> findByTeacherId(UUID teacherId);

    /**
     * Find all teachers for a subject
     */
    List<TeacherSubjectMapping> findBySubjectId(UUID subjectId);

    /**
     * Find all subject mappings for a school
     */
    List<TeacherSubjectMapping> findBySchoolId(UUID schoolId);

    /**
     * Find specific teacher-subject mapping
     */
    Optional<TeacherSubjectMapping> findByTeacherIdAndSubjectId(UUID teacherId, UUID subjectId);

    /**
     * Check if teacher is already assigned to a subject
     */
    boolean existsByTeacherIdAndSubjectId(UUID teacherId, UUID subjectId);

    /**
     * Delete teacher-subject mapping
     */
    void deleteByTeacherIdAndSubjectId(UUID teacherId, UUID subjectId);

    /**
     * Delete all subject mappings for a teacher
     */
    void deleteByTeacherId(UUID teacherId);

    /**
     * Count subjects for a teacher
     */
    long countByTeacherId(UUID teacherId);
}

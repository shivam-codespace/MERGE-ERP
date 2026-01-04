package com.mergeerp.teacherservice.repository;

import com.mergeerp.teacherservice.entity.TeacherClassMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TeacherClassMapping entity
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Repository
public interface TeacherClassMappingRepository extends JpaRepository<TeacherClassMapping, UUID> {

    /**
     * Find active class teacher by class and section
     * Business Rule: Only ONE class teacher per class-section
     */
    Optional<TeacherClassMapping> findByClassIdAndSectionIdAndIsActiveTrue(UUID classId, UUID sectionId);

    /**
     * Find all class mappings for a teacher
     */
    List<TeacherClassMapping> findByTeacherId(UUID teacherId);

    /**
     * Find active class mappings for a teacher
     */
    List<TeacherClassMapping> findByTeacherIdAndIsActiveTrue(UUID teacherId);

    /**
     * Find all class mappings for a school
     */
    List<TeacherClassMapping> findBySchoolId(UUID schoolId);

    /**
     * Check if teacher is already a class teacher for any class-section
     */
    boolean existsByTeacherIdAndIsActiveTrue(UUID teacherId);

    /**
     * Check if class-section already has a class teacher
     */
    boolean existsByClassIdAndSectionIdAndIsActiveTrue(UUID classId, UUID sectionId);

    /**
     * Deactivate all class teacher assignments for a teacher
     */
    @Query("UPDATE TeacherClassMapping tcm SET tcm.isActive = false WHERE tcm.teacher.id = :teacherId")
    void deactivateAllByTeacherId(@Param("teacherId") UUID teacherId);

    /**
     * Deactivate class teacher assignment for a specific class-section
     */
    @Query("UPDATE TeacherClassMapping tcm SET tcm.isActive = false WHERE tcm.classId = :classId AND tcm.sectionId = :sectionId")
    void deactivateByClassIdAndSectionId(@Param("classId") UUID classId, @Param("sectionId") UUID sectionId);
}

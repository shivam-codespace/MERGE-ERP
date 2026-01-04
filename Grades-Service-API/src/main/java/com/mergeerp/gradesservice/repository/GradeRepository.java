package com.mergeerp.gradesservice.repository;

import com.mergeerp.gradesservice.entity.Grade;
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
public interface GradeRepository extends JpaRepository<Grade, UUID> {

    Optional<Grade> findByIdAndStatus(UUID id, Grade.GradeStatus status);

    Optional<Grade> findByExamIdAndStudentIdAndSubjectIdAndStatus(
            UUID examId, UUID studentId, UUID subjectId, Grade.GradeStatus status);

    Page<Grade> findByStudentIdAndStatus(UUID studentId, Grade.GradeStatus status, Pageable pageable);

    Page<Grade> findBySchoolIdAndStatus(UUID schoolId, Grade.GradeStatus status, Pageable pageable);

    Page<Grade> findByTeacherIdAndStatus(UUID teacherId, Grade.GradeStatus status, Pageable pageable);

    List<Grade> findByStudentIdAndStatus(UUID studentId, Grade.GradeStatus status);

    List<Grade> findByTeacherIdAndStatus(UUID teacherId, Grade.GradeStatus status);

    @Query("SELECT AVG(g.percentage) FROM Grade g WHERE g.studentId = :studentId AND g.status = :status")
    Double findAveragePercentageByStudentId(@Param("studentId") UUID studentId, @Param("status") Grade.GradeStatus status);

    @Query("SELECT AVG(g.percentage) FROM Grade g WHERE g.teacherId = :teacherId AND g.status = :status")
    Double findAveragePercentageByTeacherId(@Param("teacherId") UUID teacherId, @Param("status") Grade.GradeStatus status);

    @Query("SELECT g.gradeValue, COUNT(g) FROM Grade g WHERE g.studentId = :studentId AND g.status = :status GROUP BY g.gradeValue")
    List<Object[]> findGradeDistributionByStudentId(@Param("studentId") UUID studentId, @Param("status") Grade.GradeStatus status);

    @Query("SELECT g.gradeValue, COUNT(g) FROM Grade g WHERE g.teacherId = :teacherId AND g.status = :status GROUP BY g.gradeValue")
    List<Object[]> findGradeDistributionByTeacherId(@Param("teacherId") UUID teacherId, @Param("status") Grade.GradeStatus status);

    @Query("SELECT COUNT(DISTINCT g.studentId) FROM Grade g WHERE g.teacherId = :teacherId AND g.status = :status")
    Long countDistinctStudentsByTeacherId(@Param("teacherId") UUID teacherId, @Param("status") Grade.GradeStatus status);
}

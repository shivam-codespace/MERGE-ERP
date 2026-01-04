package in.merge_erp.app.repository;

import in.merge_erp.app.entity.Exam;
import in.merge_erp.app.enums.ExamStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamRepository extends JpaRepository<Exam, UUID> {
    
    Page<Exam> findBySchoolId(UUID schoolId, Pageable pageable);
    
    Page<Exam> findBySchoolIdAndStatus(UUID schoolId, ExamStatus status, Pageable pageable);
    
    Optional<Exam> findByExamIdAndSchoolId(UUID examId, UUID schoolId);
    
    boolean existsBySchoolIdAndExamNameAndAcademicYear(
        UUID schoolId, String examName, String academicYear
    );
    
    @Query("SELECT e FROM Exam e WHERE e.schoolId = :schoolId " +
           "AND (:status IS NULL OR e.status = :status) " +
           "AND (:academicYear IS NULL OR e.academicYear = :academicYear)")
    Page<Exam> searchExams(
        @Param("schoolId") UUID schoolId,
        @Param("status") ExamStatus status,
        @Param("academicYear") String academicYear,
        Pageable pageable
    );
}

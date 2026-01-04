package in.merge_erp.app.repository;

import in.merge_erp.app.entity.Marks;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MarksRepository extends JpaRepository<Marks, UUID> {
    
    List<Marks> findByStudentIdAndExamId(UUID studentId, UUID examId);
    
    List<Marks> findByExamIdAndClassIdAndSectionId(
        UUID examId, UUID classId, UUID sectionId
    );
    
    Optional<Marks> findByStudentIdAndExamIdAndSubjectId(
        UUID studentId, UUID examId, UUID subjectId
    );
    
    boolean existsByStudentIdAndExamIdAndSubjectId(
        UUID studentId, UUID examId, UUID subjectId
    );
    
    Page<Marks> findByTeacherId(UUID teacherId, Pageable pageable);
    
    @Query("SELECT m FROM Marks m WHERE m.examId = :examId " +
           "AND m.classId = :classId AND m.sectionId = :sectionId " +
           "ORDER BY m.percentage DESC")
    List<Marks> findToppersByExam(
        @Param("examId") UUID examId,
        @Param("classId") UUID classId,
        @Param("sectionId") UUID sectionId,
        Pageable pageable
    );
    
    @Query("SELECT AVG(m.percentage) FROM Marks m " +
           "WHERE m.examId = :examId AND m.classId = :classId " +
           "AND m.sectionId = :sectionId")
    BigDecimal calculateClassAverage(
        @Param("examId") UUID examId,
        @Param("classId") UUID classId,
        @Param("sectionId") UUID sectionId
    );
    
    @Query("SELECT COUNT(DISTINCT m.studentId) FROM Marks m " +
           "WHERE m.examId = :examId AND m.classId = :classId " +
           "AND m.sectionId = :sectionId")
    Integer countStudentsByExam(
        @Param("examId") UUID examId,
        @Param("classId") UUID classId,
        @Param("sectionId") UUID sectionId
    );
}

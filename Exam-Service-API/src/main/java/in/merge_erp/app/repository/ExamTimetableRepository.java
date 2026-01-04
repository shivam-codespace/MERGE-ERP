package in.merge_erp.app.repository;

import in.merge_erp.app.entity.ExamTimetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExamTimetableRepository extends JpaRepository<ExamTimetable, UUID> {
    
    List<ExamTimetable> findByExamId(UUID examId);
    
    List<ExamTimetable> findByExamIdAndClassIdAndSectionId(
        UUID examId, UUID classId, UUID sectionId
    );
    
    boolean existsByExamIdAndClassIdAndSectionIdAndSubjectId(
        UUID examId, UUID classId, UUID sectionId, UUID subjectId
    );
    
    @Query("SELECT et FROM ExamTimetable et WHERE et.examId = :examId " +
           "AND et.classId = :classId AND et.sectionId = :sectionId " +
           "ORDER BY et.examDate, et.startTime")
    List<ExamTimetable> findTimetableByExamAndClass(
        @Param("examId") UUID examId,
        @Param("classId") UUID classId,
        @Param("sectionId") UUID sectionId
    );
}

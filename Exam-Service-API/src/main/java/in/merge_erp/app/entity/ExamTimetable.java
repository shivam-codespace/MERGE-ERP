package in.merge_erp.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "exam_timetable",
    uniqueConstraints = @UniqueConstraint(
        name = "unique_subject_exam",
        columnNames = {"exam_id", "class_id", "section_id", "subject_id"}
    ),
    indexes = {
        @Index(name = "idx_exam_class_section", columnList = "exam_id, class_id, section_id"),
        @Index(name = "idx_exam_date", columnList = "exam_date")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ExamTimetable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID timetableId;
    
    @Column(name = "exam_id", nullable = false)
    private UUID examId;
    
    @Column(name = "class_id", nullable = false)
    private UUID classId;
    
    @Column(name = "section_id", nullable = false)
    private UUID sectionId;
    
    @Column(name = "subject_id", nullable = false)
    private UUID subjectId;
    
    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;
    
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    private Instant updatedAt;
}

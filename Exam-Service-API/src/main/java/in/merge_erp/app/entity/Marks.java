package in.merge_erp.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "marks",
    uniqueConstraints = @UniqueConstraint(
        name = "unique_student_exam_subject",
        columnNames = {"student_id", "exam_id", "subject_id"}
    ),
    indexes = {
        @Index(name = "idx_student_exam", columnList = "student_id, exam_id"),
        @Index(name = "idx_exam_class_section", columnList = "exam_id, class_id, section_id"),
        @Index(name = "idx_teacher", columnList = "teacher_id")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Marks {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID markId;
    
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    
    @Column(name = "exam_id", nullable = false)
    private UUID examId;
    
    @Column(name = "subject_id", nullable = false)
    private UUID subjectId;
    
    @Column(name = "class_id", nullable = false)
    private UUID classId;
    
    @Column(name = "section_id", nullable = false)
    private UUID sectionId;
    
    @Column(name = "teacher_id", nullable = false)
    private UUID teacherId;
    
    @Column(name = "marks_obtained", nullable = false, precision = 5, scale = 2)
    private BigDecimal marksObtained;
    
    @Column(name = "maximum_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal maximumMarks;
    
    @Column(name = "percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentage;
    
    @Column(name = "grade", length = 5)
    private String grade;
    
    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    private Instant updatedAt;
}

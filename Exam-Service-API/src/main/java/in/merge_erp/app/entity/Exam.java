package in.merge_erp.app.entity;

import in.merge_erp.app.enums.ExamStatus;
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
import java.util.UUID;

@Entity
@Table(name = "exams", 
    uniqueConstraints = @UniqueConstraint(
        name = "unique_exam_name",
        columnNames = {"school_id", "exam_name", "academic_year"}
    ),
    indexes = {
        @Index(name = "idx_school_id", columnList = "school_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_academic_year", columnList = "academic_year")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID examId;
    
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    
    @Column(name = "exam_name", nullable = false, length = 200)
    private String examName;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ExamStatus status = ExamStatus.UPCOMING;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    private Instant updatedAt;
}

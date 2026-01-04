package com.mergeerp.attendanceservice.entity;

import com.mergeerp.attendanceservice.enums.AttendanceStatus;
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
@Table(name = "attendance", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "date"}),
    indexes = {
        @Index(name = "idx_student_date", columnList = "student_id, date"),
        @Index(name = "idx_class_section_date", columnList = "class_id, section_id, date"),
        @Index(name = "idx_school_date", columnList = "school_id, date"),
        @Index(name = "idx_teacher_date", columnList = "teacher_id, date"),
        @Index(name = "idx_status", columnList = "status")
    })
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "attendance_id")
    private UUID attendanceId;
    
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    
    @Column(name = "teacher_id", nullable = false)
    private UUID teacherId;
    
    @Column(name = "class_id", nullable = false)
    private UUID classId;
    
    @Column(name = "section_id", nullable = false)
    private UUID sectionId;
    
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    
    @Column(name = "date", nullable = false)
    private LocalDate date;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AttendanceStatus status;
    
    @Column(name = "remarks", length = 500)
    private String remarks;
    
    @Column(name = "correction")
    @Builder.Default
    private Boolean correction = false;
    
    @CreatedDate
    @Column(nullable = false, updatable = false, name = "created_at")
    private Instant createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}

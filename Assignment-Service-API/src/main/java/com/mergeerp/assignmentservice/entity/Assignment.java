package com.mergeerp.assignmentservice.entity;

import com.mergeerp.assignmentservice.enums.AssignmentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assignment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false, name = "due_date")
    private LocalDateTime dueDate;
    
    @Column(nullable = false, name = "created_by_teacher_id")
    private UUID createdByTeacherId;
    
    @Column(nullable = false, name = "class_id")
    private UUID classId;
    
    @Column(nullable = false, name = "subject_id")
    private UUID subjectId;
    
    @Column(nullable = false, name = "school_id")
    private UUID schoolId;
    
    @Column(name = "attachment_url", length = 500)
    private String attachmentUrl;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssignmentStatus status = AssignmentStatus.DRAFT;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false, name = "created_at")
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

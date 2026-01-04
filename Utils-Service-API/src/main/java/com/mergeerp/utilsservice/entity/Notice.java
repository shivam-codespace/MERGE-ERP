package com.mergeerp.utilsservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notice {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private UUID schoolId;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(nullable = false)
    private String noticeType; // HOLIDAY, EXAM, EVENT, GENERAL, URGENT
    
    @Column(nullable = false)
    private String targetAudience; // ALL, STUDENTS, TEACHERS, PARENTS, SPECIFIC_CLASS
    
    private UUID targetClassId;
    
    private String targetSection;
    
    @Column(nullable = false)
    private LocalDate publishDate;
    
    private LocalDate expiryDate;
    
    private String attachmentUrl;
    
    @Column(nullable = false)
    private UUID createdBy;
    
    private String createdByName;
    
    @Column(nullable = false)
    private String priority = "NORMAL"; // LOW, NORMAL, HIGH, URGENT
    
    @Column(nullable = false)
    private String status = "DRAFT"; // DRAFT, PUBLISHED, EXPIRED, ARCHIVED
    
    private Boolean sendNotification = false;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

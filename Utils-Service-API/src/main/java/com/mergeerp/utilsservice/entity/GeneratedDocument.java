package com.mergeerp.utilsservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "generated_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeneratedDocument {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private UUID schoolId;
    
    @Column(nullable = false)
    private String documentType; // ADMIT_CARD, FEE_SLIP, ID_CARD, REPORT_CARD, TIMETABLE, ATTENDANCE_REPORT
    
    @Column(nullable = false)
    private String fileName;
    
    @Column(nullable = false)
    private String filePath;
    
    private String fileFormat; // PDF, EXCEL
    
    private UUID studentId;
    
    private UUID classId;
    
    private UUID examId;
    
    private UUID generatedBy;
    
    private Long fileSize;
    
    @Column(nullable = false)
    private String status = "GENERATED"; // GENERATED, DOWNLOADED, EXPIRED
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime expiresAt;
}

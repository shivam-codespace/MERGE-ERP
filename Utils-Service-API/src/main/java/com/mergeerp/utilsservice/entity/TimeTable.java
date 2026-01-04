package com.mergeerp.utilsservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "timetables")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeTable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private UUID schoolId;
    
    @Column(nullable = false)
    private UUID classId;
    
    private String section;
    
    @Column(nullable = false)
    private String dayOfWeek; // MONDAY, TUESDAY, etc.
    
    @Column(nullable = false)
    private LocalTime startTime;
    
    @Column(nullable = false)
    private LocalTime endTime;
    
    @Column(nullable = false)
    private UUID subjectId;
    
    private String subjectName;
    
    @Column(nullable = false)
    private UUID teacherId;
    
    private String teacherName;
    
    private String roomNumber;
    
    @Column(nullable = false)
    private String academicYear;
    
    private String semester;
    
    @Column(nullable = false)
    private String status = "ACTIVE"; // ACTIVE, CANCELLED, RESCHEDULED
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

package com.mergeerp.teacherservice.entity;

import com.mergeerp.teacherservice.enums.BloodGroup;
import com.mergeerp.teacherservice.enums.EmploymentType;
import com.mergeerp.teacherservice.enums.Gender;
import com.mergeerp.teacherservice.enums.MaritalStatus;
import com.mergeerp.teacherservice.enums.TeacherStatus;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Teacher Entity - Complete
 * Enhanced with all required fields for educational domain
 * 
 * @author MergeERP Team
 * @version 2.0
 */
@Entity
@Table(name = "teachers",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_phone", columnNames = "phone"),
        @UniqueConstraint(name = "uk_teacher_code", columnNames = "teacher_code"),
        @UniqueConstraint(name = "uk_employee_id", columnNames = "employee_id"),
        @UniqueConstraint(name = "uk_aadhar_number", columnNames = "aadhar_number"),
        @UniqueConstraint(name = "uk_pan_number", columnNames = "pan_number")
    },
    indexes = {
        @Index(name = "idx_teacher_code", columnList = "teacher_code"),
        @Index(name = "idx_employee_id", columnList = "employee_id"),
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_phone", columnList = "phone"),
        @Index(name = "idx_school_id", columnList = "school_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_first_name", columnList = "first_name"),
        @Index(name = "idx_last_name", columnList = "last_name"),
        @Index(name = "idx_aadhar_number", columnList = "aadhar_number"),
        @Index(name = "idx_school_status", columnList = "school_id, status")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Teacher {

    // ========== Primary Key ==========
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // ========== System References ==========
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "employee_id", nullable = false, length = 50)
    private String employeeId;

    @Column(name = "teacher_code", nullable = false, length = 50)
    private String teacherCode;

    // ========== Personal Information ==========
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "middle_name", length = 100)
    private String middleName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "dob", nullable = false)
    private LocalDate dob;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 10)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group", length = 20)
    private BloodGroup bloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "marital_status", length = 20)
    private MaritalStatus maritalStatus;

    @Column(name = "nationality", length = 50)
    private String nationality;

    @Column(name = "religion", length = 50)
    private String religion;

    // ========== Contact Information ==========
    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "alternate_phone", length = 20)
    private String alternatePhone;

    @Column(name = "emergency_contact_name", length = 100)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Column(name = "emergency_contact_relation", length = 50)
    private String emergencyContactRelation;

    // ========== Address Information ==========
    @Column(name = "address", length = 200)
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "pincode", length = 10)
    private String pincode;

    @Column(name = "country", length = 100)
    private String country;

    // ========== Identity Information ==========
    @Column(name = "aadhar_number", length = 12)
    private String aadharNumber;

    @Column(name = "pan_number", length = 10)
    private String panNumber;

    // ========== Employment Information ==========
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", length = 20)
    private EmploymentType employmentType;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;

    @Column(name = "exit_date")
    private LocalDate exitDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private TeacherStatus status = TeacherStatus.ACTIVE;

    // ========== Academic Information ==========
    @Column(name = "subject_specialization", length = 200)
    private String subjectSpecialization;

    @Column(name = "highest_qualification", length = 100)
    private String highestQualification;

    @Column(name = "total_experience_years")
    private Integer totalExperienceYears;

    // ========== Bank Information ==========
    @Column(name = "bank_name", length = 100)
    private String bankName;

    @Column(name = "account_number", length = 50)
    private String accountNumber;

    @Column(name = "ifsc_code", length = 11)
    private String ifscCode;

    // ========== Additional Information ==========
    @Column(name = "profile_image_url", length = 500)
    private String profileImageUrl;

    @Column(name = "remarks", length = 1000)
    private String remarks;

    // ========== Relationships ==========
    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TeacherClassMapping> classMappings = new ArrayList<>();

    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TeacherSubjectMapping> subjectMappings = new ArrayList<>();

    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TeacherStatusHistory> statusHistory = new ArrayList<>();

    // ========== Audit Fields ==========
    @Column(name = "created_by")
    private UUID createdBy;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_by")
    private UUID updatedBy;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "deleted_by")
    private UUID deletedBy;

    // ========== Helper Methods ==========
    
    /**
     * Get full name of teacher
     */
    public String getFullName() {
        StringBuilder fullName = new StringBuilder(firstName);
        if (middleName != null && !middleName.isEmpty()) {
            fullName.append(" ").append(middleName);
        }
        fullName.append(" ").append(lastName);
        return fullName.toString();
    }

    /**
     * Check if teacher is active
     */
    public boolean isActive() {
        return status == TeacherStatus.ACTIVE;
    }

    /**
     * Check if teacher is deleted
     */
    public boolean isDeleted() {
        return status == TeacherStatus.DELETED;
    }

    /**
     * Calculate age
     */
    public int getAge() {
        if (dob == null) {
            return 0;
        }
        return LocalDate.now().getYear() - dob.getYear();
    }

    /**
     * Add class mapping
     */
    public void addClassMapping(TeacherClassMapping mapping) {
        classMappings.add(mapping);
        mapping.setTeacher(this);
    }

    /**
     * Remove class mapping
     */
    public void removeClassMapping(TeacherClassMapping mapping) {
        classMappings.remove(mapping);
        mapping.setTeacher(null);
    }

    /**
     * Add subject mapping
     */
    public void addSubjectMapping(TeacherSubjectMapping mapping) {
        subjectMappings.add(mapping);
        mapping.setTeacher(this);
    }

    /**
     * Remove subject mapping
     */
    public void removeSubjectMapping(TeacherSubjectMapping mapping) {
        subjectMappings.remove(mapping);
        mapping.setTeacher(null);
    }

    /**
     * Add status history
     */
    public void addStatusHistory(TeacherStatusHistory history) {
        statusHistory.add(history);
        history.setTeacher(this);
    }
}


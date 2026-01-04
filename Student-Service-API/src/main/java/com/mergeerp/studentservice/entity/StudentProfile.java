package com.mergeerp.studentservice.entity;

import com.mergeerp.studentservice.enums.BloodGroup;
import com.mergeerp.studentservice.enums.Category;
import com.mergeerp.studentservice.enums.Gender;
import com.mergeerp.studentservice.enums.StudentStatus;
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
 * Student Profile Entity
 * Complete student information including personal, academic, contact, and identity details
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Entity
@Table(name = "student_profiles", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_enrollment_number", columnNames = "enrollment_number"),
        @UniqueConstraint(name = "uk_user_id", columnNames = "user_id"),
        @UniqueConstraint(name = "uk_admission_number", columnNames = "admission_number"),
        @UniqueConstraint(name = "uk_aadhar_number", columnNames = "aadhar_number"),
        @UniqueConstraint(name = "uk_class_section_roll", columnNames = {"class_id", "section_id", "roll_number"})
    },
    indexes = {
        @Index(name = "idx_enrollment_number", columnList = "enrollment_number"),
        @Index(name = "idx_admission_number", columnList = "admission_number"),
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_school_id", columnList = "school_id"),
        @Index(name = "idx_class_id", columnList = "class_id"),
        @Index(name = "idx_section_id", columnList = "section_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_first_name", columnList = "first_name"),
        @Index(name = "idx_last_name", columnList = "last_name"),
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_phone", columnList = "phone"),
        @Index(name = "idx_aadhar_number", columnList = "aadhar_number"),
        @Index(name = "idx_admission_date", columnList = "admission_date"),
        @Index(name = "idx_academic_year", columnList = "academic_year"),
        @Index(name = "idx_school_class_section_status", columnList = "school_id, class_id, section_id, status")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class StudentProfile {

    // ========== Primary Key ==========
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // ========== System References ==========
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "admission_number", nullable = false, length = 50)
    private String admissionNumber;

    @Column(name = "enrollment_number", nullable = false, length = 50)
    private String enrollmentNumber;

    // ========== Personal Information ==========
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "middle_name", length = 100)
    private String middleName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group", length = 20)
    private BloodGroup bloodGroup;

    @Column(name = "nationality", length = 50)
    private String nationality;

    @Column(name = "religion", length = 50)
    private String religion;

    @Column(name = "caste", length = 50)
    private String caste;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private Category category;

    @Column(name = "mother_tongue", length = 50)
    private String motherTongue;

    // ========== Contact Information ==========
    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "alternate_phone", length = 20)
    private String alternatePhone;

    @Column(name = "emergency_contact_name", length = 100)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Column(name = "emergency_contact_relation", length = 50)
    private String emergencyContactRelation;

    // ========== Identity Information ==========
    @Column(name = "aadhar_number", length = 12)
    private String aadharNumber;

    @Column(name = "birth_certificate_number", length = 50)
    private String birthCertificateNumber;

    // ========== Academic Information ==========
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "class_id", nullable = false)
    private UUID classId;

    @Column(name = "section_id", nullable = false)
    private UUID sectionId;

    @Column(name = "roll_number", length = 20)
    private String rollNumber;

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private StudentStatus status = StudentStatus.ACTIVE;

    // ========== Previous School Information ==========
    @Column(name = "previous_school_name", length = 200)
    private String previousSchoolName;

    @Column(name = "previous_class", length = 50)
    private String previousClass;

    @Column(name = "tc_number", length = 50)
    private String tcNumber;

    @Column(name = "tc_date")
    private LocalDate tcDate;

    @Column(name = "tc_issued_by", length = 200)
    private String tcIssuedBy;

    // ========== Medical Information ==========
    @Column(name = "medical_conditions", length = 500)
    private String medicalConditions;

    @Column(name = "allergies", length = 500)
    private String allergies;

    @Column(name = "medications", length = 500)
    private String medications;

    @Column(name = "doctor_name", length = 100)
    private String doctorName;

    @Column(name = "doctor_phone", length = 20)
    private String doctorPhone;

    // ========== Transport Information ==========
    @Column(name = "transport_required")
    @Builder.Default
    private Boolean transportRequired = false;

    @Column(name = "route_id")
    private UUID routeId;

    @Column(name = "pickup_point", length = 200)
    private String pickupPoint;

    @Column(name = "drop_point", length = 200)
    private String dropPoint;

    // ========== Hostel Information ==========
    @Column(name = "hostel_required")
    @Builder.Default
    private Boolean hostelRequired = false;

    @Column(name = "hostel_id")
    private UUID hostelId;

    @Column(name = "room_number", length = 20)
    private String roomNumber;

    // ========== Fee Information ==========
    @Column(name = "fee_category", length = 50)
    private String feeCategory;

    @Column(name = "concession_type", length = 50)
    private String concessionType;

    @Column(name = "concession_amount")
    private Double concessionAmount;

    @Column(name = "concession_percentage")
    private Double concessionPercentage;

    // ========== Additional Information ==========
    @Column(name = "remarks", length = 1000)
    private String remarks;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    // ========== Relationships ==========
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentAddress> addresses = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentDocument> documents = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentGuardianMapping> guardianMappings = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentStatusHistory> statusHistory = new ArrayList<>();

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
     * Get full name of student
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
     * Check if student is active
     */
    public boolean isActive() {
        return status == StudentStatus.ACTIVE;
    }

    /**
     * Check if student is deleted
     */
    public boolean isDeleted() {
        return status == StudentStatus.DELETED;
    }

    /**
     * Calculate age
     */
    public int getAge() {
        if (dateOfBirth == null) {
            return 0;
        }
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    /**
     * Add address
     */
    public void addAddress(StudentAddress address) {
        addresses.add(address);
        address.setStudent(this);
    }

    /**
     * Remove address
     */
    public void removeAddress(StudentAddress address) {
        addresses.remove(address);
        address.setStudent(null);
    }

    /**
     * Add document
     */
    public void addDocument(StudentDocument document) {
        documents.add(document);
        document.setStudent(this);
    }

    /**
     * Remove document
     */
    public void removeDocument(StudentDocument document) {
        documents.remove(document);
        document.setStudent(null);
    }

    /**
     * Add guardian mapping
     */
    public void addGuardianMapping(StudentGuardianMapping mapping) {
        guardianMappings.add(mapping);
        mapping.setStudent(this);
    }

    /**
     * Remove guardian mapping
     */
    public void removeGuardianMapping(StudentGuardianMapping mapping) {
        guardianMappings.remove(mapping);
        mapping.setStudent(null);
    }

    /**
     * Add status history
     */
    public void addStatusHistory(StudentStatusHistory history) {
        statusHistory.add(history);
        history.setStudent(this);
    }
}

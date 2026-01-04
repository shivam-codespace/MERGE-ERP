package com.mergeerp.parentservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "parents", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"email", "school_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Parent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false, length = 100)
    private String firstName;
    
    @Column(nullable = false, length = 100)
    private String lastName;
    
    @Column(nullable = false, length = 255)
    private String email;
    
    @Column(nullable = false, length = 20)
    private String phoneNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RelationType relationType;
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    private String city;
    
    private String state;
    
    private String zipCode;
    
    private String avatarUrl;
    
    @Column(nullable = false)
    private UUID schoolId;
    
    @Column(nullable = false)
    private UUID userId; // Link to User-Service
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "parent_students", joinColumns = @JoinColumn(name = "parent_id"))
    @Column(name = "student_id")
    @Builder.Default
    private Set<UUID> studentIds = new HashSet<>();
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private UserRole role = UserRole.PARENT;
    
    private String occupation;
    
    private String emergencyContact;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    // Enums
    public enum RelationType {
        FATHER,
        MOTHER,
        GUARDIAN,
        GRANDFATHER,
        GRANDMOTHER,
        UNCLE,
        AUNT,
        OTHER
    }
    
    public enum UserRole {
        PARENT
    }
    
    // Helper methods
    public void addStudent(UUID studentId) {
        this.studentIds.add(studentId);
    }
    
    public void removeStudent(UUID studentId) {
        this.studentIds.remove(studentId);
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
}

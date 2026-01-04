package com.mergeerp.studentservice.mapper;

import com.mergeerp.studentservice.dto.response.StudentResponse;
import com.mergeerp.studentservice.entity.StudentProfile;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentResponse toResponse(StudentProfile student) {
        if (student == null) {
            return null;
        }

        return StudentResponse.builder()
                .id(student.getId())
                .userId(student.getUserId())
                .enrollmentNumber(student.getEnrollmentNumber())
                .classId(student.getClassId())
                .sectionId(student.getSectionId())
                .schoolId(student.getSchoolId())
                .rollNumber(student.getRollNumber())
                .guardianId(student.getGuardianId())
                .admissionDate(student.getAdmissionDate())
                .academicYear(student.getAcademicYear())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                // TODO: Fetch user details via Feign client
                .fullName("Student Name") // Placeholder
                .email("student@example.com") // Placeholder
                .phone("+1234567890") // Placeholder
                .className("Class Name") // Placeholder
                .guardianName("Guardian Name") // Placeholder
                .guardianPhone("+1234567891") // Placeholder
                .build();
    }

    // TODO: Implement method to fetch and map user details
    // public StudentResponse toResponseWithUserDetails(StudentProfile student, UserProfile userProfile, ParentProfile guardian)
    
    // TODO: Implement method to fetch and map class details
    // public StudentResponse toResponseWithClassDetails(StudentProfile student, ClassInfo classInfo)
}

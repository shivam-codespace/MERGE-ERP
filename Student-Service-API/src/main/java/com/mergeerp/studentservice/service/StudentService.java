package com.mergeerp.studentservice.service;

import com.mergeerp.studentservice.dto.request.CreateStudentRequest;
import com.mergeerp.studentservice.dto.request.UpdateStudentRequest;
import com.mergeerp.studentservice.dto.response.PaginatedResponse;
import com.mergeerp.studentservice.dto.response.StudentResponse;

import java.util.UUID;

public interface StudentService {
    
    StudentResponse createStudent(CreateStudentRequest request);
    
    StudentResponse updateStudent(UUID id, UpdateStudentRequest request);
    
    StudentResponse getStudentById(UUID id);
    
    PaginatedResponse<StudentResponse> listStudents(
            int page, 
            int size, 
            UUID classId, 
            UUID schoolId, 
            UUID sectionId
    );
    
    PaginatedResponse<StudentResponse> listStudentsByGuardian(
            UUID guardianId, 
            int page, 
            int size
    );
    
    PaginatedResponse<StudentResponse> searchStudents(
            String search, 
            int page, 
            int size
    );
    
    void deleteStudent(UUID id);
    
    StudentResponse getStudentByEnrollmentNumber(String enrollmentNumber);
    
    StudentResponse getStudentByUserId(UUID userId);
    
    long getStudentCountBySchool(UUID schoolId);
    
    long getStudentCountByClass(UUID classId);
}

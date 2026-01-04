package com.mergeerp.gradesservice.service;

import com.mergeerp.gradesservice.client.ExamServiceClient;
import com.mergeerp.gradesservice.client.StudentServiceClient;
import com.mergeerp.gradesservice.client.TeacherServiceClient;
import com.mergeerp.gradesservice.dto.GradeCreateRequest;
import com.mergeerp.gradesservice.dto.GradeResponse;
import com.mergeerp.gradesservice.entity.Grade;
import com.mergeerp.gradesservice.exception.DuplicateGradeEntryException;
import com.mergeerp.gradesservice.exception.UnauthorizedGradeAccessException;
import com.mergeerp.gradesservice.mapper.GradeMapper;
import com.mergeerp.gradesservice.repository.GradeRepository;
import com.mergeerp.gradesservice.service.impl.GradeServiceImpl;
import com.mergeerp.gradesservice.util.GradeCalculator;
import com.mergeerp.gradesservice.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private GradeMapper gradeMapper;

    @Mock
    private GradeCalculator gradeCalculator;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private StudentServiceClient studentServiceClient;

    @Mock
    private ExamServiceClient examServiceClient;

    @Mock
    private TeacherServiceClient teacherServiceClient;

    @InjectMocks
    private GradeServiceImpl gradeService;

    private UUID studentId;
    private UUID examId;
    private UUID subjectId;
    private UUID teacherId;
    private UUID schoolId;
    private String token;

    @BeforeEach
    void setUp() {
        studentId = UUID.randomUUID();
        examId = UUID.randomUUID();
        subjectId = UUID.randomUUID();
        teacherId = UUID.randomUUID();
        schoolId = UUID.randomUUID();
        token = "test-token";
    }

    @Test
    void testCreateGrade_Success_AsTeacher() {
        // Arrange
        GradeCreateRequest request = GradeCreateRequest.builder()
                .studentId(studentId)
                .examId(examId)
                .subjectId(subjectId)
                .teacherId(teacherId)
                .schoolId(schoolId)
                .marksObtained(85.0)
                .totalMarks(100.0)
                .build();

        when(jwtUtil.extractRole(token)).thenReturn("TEACHER");
        when(jwtUtil.extractUserId(token)).thenReturn(teacherId);
        when(jwtUtil.extractSchoolId(token)).thenReturn(schoolId);
        when(gradeRepository.findByExamIdAndStudentIdAndSubjectIdAndStatus(any(), any(), any(), any()))
                .thenReturn(Optional.empty());
        
        Grade grade = new Grade();
        grade.setId(UUID.randomUUID());
        when(gradeMapper.toEntity(request)).thenReturn(grade);
        when(gradeCalculator.calculatePercentage(85.0, 100.0)).thenReturn(85.0);
        when(gradeCalculator.calculateGradeValue(85.0)).thenReturn("A");
        when(gradeRepository.save(any(Grade.class))).thenReturn(grade);
        
        GradeResponse expectedResponse = new GradeResponse();
        when(gradeMapper.toResponse(grade)).thenReturn(expectedResponse);

        // Act
        GradeResponse result = gradeService.createGrade(request, token);

        // Assert
        assertNotNull(result);
        verify(gradeRepository).save(any(Grade.class));
    }

    @Test
    void testCreateGrade_DuplicateEntry_ThrowsException() {
        // Arrange
        GradeCreateRequest request = GradeCreateRequest.builder()
                .studentId(studentId)
                .examId(examId)
                .subjectId(subjectId)
                .teacherId(teacherId)
                .schoolId(schoolId)
                .marksObtained(85.0)
                .totalMarks(100.0)
                .build();

        when(jwtUtil.extractRole(token)).thenReturn("TEACHER");
        when(jwtUtil.extractUserId(token)).thenReturn(teacherId);
        when(jwtUtil.extractSchoolId(token)).thenReturn(schoolId);
        
        Grade existingGrade = new Grade();
        when(gradeRepository.findByExamIdAndStudentIdAndSubjectIdAndStatus(any(), any(), any(), any()))
                .thenReturn(Optional.of(existingGrade));

        // Act & Assert
        assertThrows(DuplicateGradeEntryException.class, () -> 
            gradeService.createGrade(request, token));
    }

    @Test
    void testCreateGrade_StudentRole_ThrowsException() {
        // Arrange
        GradeCreateRequest request = GradeCreateRequest.builder()
                .studentId(studentId)
                .examId(examId)
                .subjectId(subjectId)
                .teacherId(teacherId)
                .schoolId(schoolId)
                .marksObtained(85.0)
                .totalMarks(100.0)
                .build();

        when(jwtUtil.extractRole(token)).thenReturn("STUDENT");
        when(jwtUtil.extractUserId(token)).thenReturn(studentId);
        when(jwtUtil.extractSchoolId(token)).thenReturn(schoolId);

        // Act & Assert
        assertThrows(UnauthorizedGradeAccessException.class, () -> 
            gradeService.createGrade(request, token));
    }

    @Test
    void testCreateGrade_TeacherCreatingForOtherTeacher_ThrowsException() {
        // Arrange
        UUID otherTeacherId = UUID.randomUUID();
        GradeCreateRequest request = GradeCreateRequest.builder()
                .studentId(studentId)
                .examId(examId)
                .subjectId(subjectId)
                .teacherId(otherTeacherId)
                .schoolId(schoolId)
                .marksObtained(85.0)
                .totalMarks(100.0)
                .build();

        when(jwtUtil.extractRole(token)).thenReturn("TEACHER");
        when(jwtUtil.extractUserId(token)).thenReturn(teacherId);
        when(jwtUtil.extractSchoolId(token)).thenReturn(schoolId);

        // Act & Assert
        assertThrows(UnauthorizedGradeAccessException.class, () -> 
            gradeService.createGrade(request, token));
    }
}

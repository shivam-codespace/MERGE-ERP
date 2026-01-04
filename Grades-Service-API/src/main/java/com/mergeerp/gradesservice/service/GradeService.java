package com.mergeerp.gradesservice.service;

import com.mergeerp.gradesservice.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface GradeService {

    GradeResponse createGrade(GradeCreateRequest request, String token);

    GradeResponse updateGrade(UUID gradeId, GradeUpdateRequest request, String token);

    void deleteGrade(UUID gradeId, String token);

    GradeResponse getGradeById(UUID gradeId, String token);

    Page<GradeResponse> getGradesByStudent(UUID studentId, String token, Pageable pageable);

    Page<GradeResponse> listGrades(UUID schoolId, UUID classId, UUID examId, UUID subjectId, 
                                    UUID teacherId, String gradeValue, String token, Pageable pageable);

    GradeDashboardResponse getStudentDashboard(UUID studentId, String token);

    TeacherDashboardResponse getTeacherDashboard(UUID teacherId, String token);
}

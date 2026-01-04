package com.mergeerp.gradesservice.service.impl;

import com.mergeerp.gradesservice.client.ExamServiceClient;
import com.mergeerp.gradesservice.client.StudentServiceClient;
import com.mergeerp.gradesservice.client.TeacherServiceClient;
import com.mergeerp.gradesservice.dto.*;
import com.mergeerp.gradesservice.entity.Grade;
import com.mergeerp.gradesservice.exception.*;
import com.mergeerp.gradesservice.mapper.GradeMapper;
import com.mergeerp.gradesservice.repository.GradeRepository;
import com.mergeerp.gradesservice.service.GradeService;
import com.mergeerp.gradesservice.util.GradeCalculator;
import com.mergeerp.gradesservice.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GradeServiceImpl implements GradeService {

    private final GradeRepository gradeRepository;
    private final GradeMapper gradeMapper;
    private final GradeCalculator gradeCalculator;
    private final JwtUtil jwtUtil;
    private final StudentServiceClient studentServiceClient;
    private final ExamServiceClient examServiceClient;
    private final TeacherServiceClient teacherServiceClient;

    @Override
    @Transactional
    public GradeResponse createGrade(GradeCreateRequest request, String token) {
        String role = jwtUtil.extractRole(token);
        UUID userId = jwtUtil.extractUserId(token);
        UUID userSchoolId = jwtUtil.extractSchoolId(token);

        // Validate permissions
        validateCreatePermission(role, userId, userSchoolId, request);

        // Check for duplicate entry
        Optional<Grade> existingGrade = gradeRepository.findByExamIdAndStudentIdAndSubjectIdAndStatus(
                request.getExamId(), request.getStudentId(), request.getSubjectId(), Grade.GradeStatus.ACTIVE);
        
        if (existingGrade.isPresent()) {
            throw new DuplicateGradeEntryException(
                    "Grade already exists for this student, exam, and subject combination");
        }

        // Validate related entities via Feign clients
        try {
            studentServiceClient.getStudentById(request.getStudentId(), token);
            examServiceClient.getExamById(request.getExamId(), token);
        } catch (Exception e) {
            throw new InvalidMarksException("Invalid student, exam, or subject ID");
        }

        // Create grade entity
        Grade grade = gradeMapper.toEntity(request);
        
        // Calculate percentage and grade value
        double percentage = gradeCalculator.calculatePercentage(
                request.getMarksObtained(), request.getTotalMarks());
        String gradeValue = gradeCalculator.calculateGradeValue(percentage);
        
        grade.setPercentage(percentage);
        grade.setGradeValue(gradeValue);
        grade.setStatus(Grade.GradeStatus.ACTIVE);
        grade.setCreatedBy(userId);

        Grade savedGrade = gradeRepository.save(grade);
        log.info("Grade created successfully with ID: {}", savedGrade.getId());
        
        return gradeMapper.toResponse(savedGrade);
    }

    @Override
    @Transactional
    public GradeResponse updateGrade(UUID gradeId, GradeUpdateRequest request, String token) {
        String role = jwtUtil.extractRole(token);
        UUID userId = jwtUtil.extractUserId(token);
        UUID userSchoolId = jwtUtil.extractSchoolId(token);

        Grade grade = gradeRepository.findByIdAndStatus(gradeId, Grade.GradeStatus.ACTIVE)
                .orElseThrow(() -> new GradeNotFoundException("Grade not found with ID: " + gradeId));

        // Validate permissions
        validateUpdatePermission(role, userId, userSchoolId, grade);

        // Update fields
        if (request.getMarksObtained() != null) {
            grade.setMarksObtained(request.getMarksObtained());
        }
        if (request.getTotalMarks() != null) {
            grade.setTotalMarks(request.getTotalMarks());
        }
        if (request.getRemarks() != null) {
            grade.setRemarks(request.getRemarks());
        }

        // Recalculate percentage and grade value
        double percentage = gradeCalculator.calculatePercentage(
                grade.getMarksObtained(), grade.getTotalMarks());
        String gradeValue = gradeCalculator.calculateGradeValue(percentage);
        
        grade.setPercentage(percentage);
        grade.setGradeValue(gradeValue);

        Grade updatedGrade = gradeRepository.save(grade);
        log.info("Grade updated successfully with ID: {}", updatedGrade.getId());
        
        return gradeMapper.toResponse(updatedGrade);
    }

    @Override
    @Transactional
    public void deleteGrade(UUID gradeId, String token) {
        String role = jwtUtil.extractRole(token);
        UUID userSchoolId = jwtUtil.extractSchoolId(token);

        Grade grade = gradeRepository.findByIdAndStatus(gradeId, Grade.GradeStatus.ACTIVE)
                .orElseThrow(() -> new GradeNotFoundException("Grade not found with ID: " + gradeId));

        // Only School Admin and Super Admin can delete
        if (!role.equals("SUPER_ADMIN") && !role.equals("SCHOOL_ADMIN")) {
            throw new UnauthorizedGradeAccessException("You don't have permission to delete grades");
        }

        // School Admin can only delete grades in their school
        if (role.equals("SCHOOL_ADMIN") && !grade.getSchoolId().equals(userSchoolId)) {
            throw new UnauthorizedGradeAccessException("You can only delete grades in your school");
        }

        grade.setStatus(Grade.GradeStatus.DELETED);
        gradeRepository.save(grade);
        log.info("Grade soft deleted with ID: {}", gradeId);
    }

    @Override
    public GradeResponse getGradeById(UUID gradeId, String token) {
        String role = jwtUtil.extractRole(token);
        UUID userId = jwtUtil.extractUserId(token);
        UUID userSchoolId = jwtUtil.extractSchoolId(token);

        Grade grade = gradeRepository.findByIdAndStatus(gradeId, Grade.GradeStatus.ACTIVE)
                .orElseThrow(() -> new GradeNotFoundException("Grade not found with ID: " + gradeId));

        // Validate access permission
        validateReadPermission(role, userId, userSchoolId, grade, token);

        return gradeMapper.toResponse(grade);
    }

    @Override
    public Page<GradeResponse> getGradesByStudent(UUID studentId, String token, Pageable pageable) {
        String role = jwtUtil.extractRole(token);
        UUID userId = jwtUtil.extractUserId(token);
        UUID userSchoolId = jwtUtil.extractSchoolId(token);

        // Validate access
        validateStudentGradeAccess(role, userId, userSchoolId, studentId, token);

        Page<Grade> grades = gradeRepository.findByStudentIdAndStatus(studentId, Grade.GradeStatus.ACTIVE, pageable);
        return grades.map(gradeMapper::toResponse);
    }

    @Override
    public Page<GradeResponse> listGrades(UUID schoolId, UUID classId, UUID examId, UUID subjectId,
                                          UUID teacherId, String gradeValue, String token, Pageable pageable) {
        String role = jwtUtil.extractRole(token);
        UUID userSchoolId = jwtUtil.extractSchoolId(token);

        // Apply school filter based on role
        if (role.equals("SCHOOL_ADMIN") && !userSchoolId.equals(schoolId)) {
            throw new UnauthorizedGradeAccessException("You can only view grades in your school");
        }

        // For simplicity, returning all grades with school filter
        // In production, implement complex filtering with Specification
        Page<Grade> grades;
        if (schoolId != null) {
            grades = gradeRepository.findBySchoolIdAndStatus(schoolId, Grade.GradeStatus.ACTIVE, pageable);
        } else if (teacherId != null) {
            grades = gradeRepository.findByTeacherIdAndStatus(teacherId, Grade.GradeStatus.ACTIVE, pageable);
        } else {
            grades = gradeRepository.findAll(pageable);
        }

        return grades.map(gradeMapper::toResponse);
    }

    @Override
    public GradeDashboardResponse getStudentDashboard(UUID studentId, String token) {
        String role = jwtUtil.extractRole(token);
        UUID userId = jwtUtil.extractUserId(token);
        UUID userSchoolId = jwtUtil.extractSchoolId(token);

        // Validate access
        validateStudentGradeAccess(role, userId, userSchoolId, studentId, token);

        // Calculate overall percentage
        Double overallPercentage = gradeRepository.findAveragePercentageByStudentId(
                studentId, Grade.GradeStatus.ACTIVE);

        // Get grade distribution
        List<Object[]> distributionData = gradeRepository.findGradeDistributionByStudentId(
                studentId, Grade.GradeStatus.ACTIVE);
        Map<String, Long> gradeDistribution = new HashMap<>();
        gradeDistribution.put("A+", 0L);
        gradeDistribution.put("A", 0L);
        gradeDistribution.put("B", 0L);
        gradeDistribution.put("C", 0L);
        gradeDistribution.put("D", 0L);
        gradeDistribution.put("F", 0L);
        
        for (Object[] data : distributionData) {
            gradeDistribution.put((String) data[0], (Long) data[1]);
        }

        // Get recent grades
        List<Grade> recentGrades = gradeRepository.findByStudentIdAndStatus(
                studentId, Grade.GradeStatus.ACTIVE);
        List<GradeDashboardResponse.RecentGrade> recentGradeList = recentGrades.stream()
                .sorted(Comparator.comparing(Grade::getCreatedAt).reversed())
                .limit(5)
                .map(g -> GradeDashboardResponse.RecentGrade.builder()
                        .subject("Subject-" + g.getSubjectId()) // In production, fetch from Subject service
                        .percentage(g.getPercentage())
                        .gradeValue(g.getGradeValue())
                        .build())
                .collect(Collectors.toList());

        return GradeDashboardResponse.builder()
                .overallPercentage(overallPercentage != null ? overallPercentage : 0.0)
                .gradeDistribution(gradeDistribution)
                .recentGrades(recentGradeList)
                .build();
    }

    @Override
    public TeacherDashboardResponse getTeacherDashboard(UUID teacherId, String token) {
        String role = jwtUtil.extractRole(token);
        UUID userId = jwtUtil.extractUserId(token);

        // Teachers can only view their own dashboard
        if (role.equals("TEACHER") && !userId.equals(teacherId)) {
            throw new UnauthorizedGradeAccessException("You can only view your own dashboard");
        }

        // Count distinct students
        Long totalGradedStudents = gradeRepository.countDistinctStudentsByTeacherId(
                teacherId, Grade.GradeStatus.ACTIVE);

        // Calculate average class percentage
        Double averageClassPercentage = gradeRepository.findAveragePercentageByTeacherId(
                teacherId, Grade.GradeStatus.ACTIVE);

        // Get grade distribution
        List<Object[]> distributionData = gradeRepository.findGradeDistributionByTeacherId(
                teacherId, Grade.GradeStatus.ACTIVE);
        Map<String, Long> gradeDistribution = new HashMap<>();
        gradeDistribution.put("A+", 0L);
        gradeDistribution.put("A", 0L);
        gradeDistribution.put("B", 0L);
        gradeDistribution.put("C", 0L);
        gradeDistribution.put("D", 0L);
        gradeDistribution.put("F", 0L);
        
        for (Object[] data : distributionData) {
            gradeDistribution.put((String) data[0], (Long) data[1]);
        }

        // Get recent graded students
        List<Grade> recentGrades = gradeRepository.findByTeacherIdAndStatus(
                teacherId, Grade.GradeStatus.ACTIVE);
        List<TeacherDashboardResponse.RecentGraded> recentGradedList = recentGrades.stream()
                .sorted(Comparator.comparing(Grade::getCreatedAt).reversed())
                .limit(5)
                .map(g -> TeacherDashboardResponse.RecentGraded.builder()
                        .studentName("Student-" + g.getStudentId()) // In production, fetch from Student service
                        .subject("Subject-" + g.getSubjectId())
                        .percentage(g.getPercentage())
                        .gradeValue(g.getGradeValue())
                        .build())
                .collect(Collectors.toList());

        return TeacherDashboardResponse.builder()
                .totalGradedStudents(totalGradedStudents)
                .averageClassPercentage(averageClassPercentage != null ? averageClassPercentage : 0.0)
                .gradeDistribution(gradeDistribution)
                .recentGraded(recentGradedList)
                .build();
    }

    // Helper methods for permission validation

    private void validateCreatePermission(String role, UUID userId, UUID userSchoolId, GradeCreateRequest request) {
        if (role.equals("STUDENT") || role.equals("PARENT")) {
            throw new UnauthorizedGradeAccessException("Students and parents cannot create grades");
        }

        if (role.equals("TEACHER")) {
            // Teacher can only create for their assigned students
            if (!request.getTeacherId().equals(userId)) {
                throw new UnauthorizedGradeAccessException("Teachers can only create grades for their own classes");
            }
        }

        if (role.equals("SCHOOL_ADMIN")) {
            // School Admin can only create for their school
            if (!request.getSchoolId().equals(userSchoolId)) {
                throw new UnauthorizedGradeAccessException("You can only create grades for your school");
            }
        }
    }

    private void validateUpdatePermission(String role, UUID userId, UUID userSchoolId, Grade grade) {
        if (role.equals("STUDENT") || role.equals("PARENT")) {
            throw new UnauthorizedGradeAccessException("Students and parents cannot update grades");
        }

        if (role.equals("TEACHER")) {
            // Teacher can only update their own submitted grades
            if (!grade.getTeacherId().equals(userId)) {
                throw new UnauthorizedGradeAccessException("Teachers can only update their own submitted grades");
            }
        }

        if (role.equals("SCHOOL_ADMIN")) {
            // School Admin can only update grades in their school
            if (!grade.getSchoolId().equals(userSchoolId)) {
                throw new UnauthorizedGradeAccessException("You can only update grades in your school");
            }
        }
    }

    private void validateReadPermission(String role, UUID userId, UUID userSchoolId, Grade grade, String token) {
        if (role.equals("SUPER_ADMIN")) {
            return; // Super admin can view all
        }

        if (role.equals("SCHOOL_ADMIN")) {
            if (!grade.getSchoolId().equals(userSchoolId)) {
                throw new UnauthorizedGradeAccessException("You can only view grades in your school");
            }
            return;
        }

        if (role.equals("TEACHER")) {
            if (!grade.getTeacherId().equals(userId)) {
                throw new UnauthorizedGradeAccessException("Teachers can only view grades for their classes");
            }
            return;
        }

        if (role.equals("STUDENT")) {
            if (!grade.getStudentId().equals(userId)) {
                throw new UnauthorizedGradeAccessException("Students can only view their own grades");
            }
            return;
        }

        if (role.equals("PARENT")) {
            // In production, verify parent-child relationship via Parent service
            throw new UnauthorizedGradeAccessException("Parents can only view their child's grades");
        }
    }

    private void validateStudentGradeAccess(String role, UUID userId, UUID userSchoolId, UUID studentId, String token) {
        if (role.equals("SUPER_ADMIN")) {
            return; // Super admin can view all
        }

        if (role.equals("SCHOOL_ADMIN")) {
            // Verify student belongs to admin's school
            try {
                StudentServiceClient.StudentResponse student = studentServiceClient.getStudentById(studentId, token);
                if (!student.schoolId().equals(userSchoolId)) {
                    throw new UnauthorizedGradeAccessException("Student does not belong to your school");
                }
            } catch (Exception e) {
                throw new UnauthorizedGradeAccessException("Unable to verify student access");
            }
            return;
        }

        if (role.equals("TEACHER")) {
            // Verify student is assigned to teacher
            try {
                List<UUID> assignedStudents = teacherServiceClient.getAssignedStudents(userId, token);
                if (!assignedStudents.contains(studentId)) {
                    throw new UnauthorizedGradeAccessException("Student is not assigned to you");
                }
            } catch (Exception e) {
                throw new UnauthorizedGradeAccessException("Unable to verify student assignment");
            }
            return;
        }

        if (role.equals("STUDENT")) {
            if (!userId.equals(studentId)) {
                throw new UnauthorizedGradeAccessException("You can only view your own grades");
            }
            return;
        }

        if (role.equals("PARENT")) {
            // In production, verify parent-child relationship
            throw new UnauthorizedGradeAccessException("Parents can only view their child's grades");
        }
    }
}

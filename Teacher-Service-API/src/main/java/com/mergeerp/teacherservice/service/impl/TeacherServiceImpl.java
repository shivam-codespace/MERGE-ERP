package com.mergeerp.teacherservice.service.impl;

import com.mergeerp.teacherservice.dto.request.TeacherCreateRequest;
import com.mergeerp.teacherservice.dto.request.TeacherStatusUpdateRequest;
import com.mergeerp.teacherservice.dto.request.TeacherUpdateRequest;
import com.mergeerp.teacherservice.dto.response.PaginatedResponse;
import com.mergeerp.teacherservice.dto.response.TeacherDashboardResponse;
import com.mergeerp.teacherservice.dto.response.TeacherResponse;
import com.mergeerp.teacherservice.entity.Teacher;
import com.mergeerp.teacherservice.enums.TeacherStatus;
import com.mergeerp.teacherservice.exception.*;
import com.mergeerp.teacherservice.mapper.TeacherMapper;
import com.mergeerp.teacherservice.repository.TeacherRepository;
import com.mergeerp.teacherservice.service.TeacherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final TeacherMapper teacherMapper;

    @Override
    @Transactional
    public TeacherResponse createTeacher(TeacherCreateRequest request, UUID createdBy, UUID schoolAdminSchoolId) {
        log.info("Creating teacher with email: {}", request.getEmail());
        
        // Validate school admin is creating teacher for their own school
        if (!request.getSchoolId().equals(schoolAdminSchoolId)) {
            throw new SchoolMismatchException(
                "School admin can only create teachers for their own school"
            );
        }
        
        // Validate age (minimum 21 years)
        if (request.getDob() != null) {
            int age = LocalDate.now().getYear() - request.getDob().getYear();
            if (age < 21) {
                throw new InvalidAgeException("Teacher must be at least 21 years old");
            }
        }
        
        // Validate email uniqueness
        if (teacherRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                "Teacher with email " + request.getEmail() + " already exists"
            );
        }
        
        // Validate phone uniqueness
        if (teacherRepository.existsByPhone(request.getPhone())) {
            throw new PhoneAlreadyExistsException(
                "Teacher with phone " + request.getPhone() + " already exists"
            );
        }
        
        // Validate Aadhar uniqueness
        if (request.getAadharNumber() != null && teacherRepository.existsByAadharNumber(request.getAadharNumber())) {
            throw new DuplicateEmployeeIdException(
                "Teacher with Aadhar number " + request.getAadharNumber() + " already exists"
            );
        }
        
        // Validate PAN uniqueness
        if (request.getPanNumber() != null && teacherRepository.existsByPanNumber(request.getPanNumber())) {
            throw new DuplicateEmployeeIdException(
                "Teacher with PAN number " + request.getPanNumber() + " already exists"
            );
        }
        
        // TODO: Validate school exists via Feign client
        
        // Map request to entity
        Teacher teacher = teacherMapper.toEntity(request);
        
        // Set system-generated fields
        teacher.setEmployeeId(generateEmployeeId());
        teacher.setTeacherCode(generateTeacherCode());
        teacher.setStatus(TeacherStatus.ACTIVE);
        teacher.setCreatedBy(createdBy);
        
        if (teacher.getJoinDate() == null) {
            teacher.setJoinDate(LocalDate.now());
        }
        
        Teacher savedTeacher = teacherRepository.save(teacher);
        log.info("Teacher created successfully with ID: {}, Employee ID: {}, Teacher Code: {}", 
                savedTeacher.getId(), savedTeacher.getEmployeeId(), savedTeacher.getTeacherCode());
        
        // TODO: Send welcome email event (Kafka or internal event)
        
        return teacherMapper.toResponse(savedTeacher);
    }

    @Override
    public TeacherResponse getTeacherById(UUID teacherId, String role, UUID userId, UUID userSchoolId) {
        log.info("Fetching teacher with ID: {}", teacherId);
        
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new TeacherNotFoundException("Teacher not found with ID: " + teacherId));
        
        // Role-based access control
        validateTeacherAccess(teacher, role, userId, userSchoolId);
        
        return teacherMapper.toResponse(teacher);
    }

    @Override
    public PaginatedResponse<TeacherResponse> getAllTeachers(
            int page, int size, String role, UUID userSchoolId,
            UUID schoolId, TeacherStatus status, String subject, String search) {
        
        log.info("Listing teachers - role: {}, page: {}, size: {}", role, page, size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Teacher> teacherPage;
        
        // Role-based filtering
        if ("ROLE_TEACHER".equals(role)) {
            throw new UnauthorizedTeacherAccessException("Teachers cannot list other teachers");
        }
        
        if (search != null && !search.trim().isEmpty()) {
            // Search functionality
            if ("ROLE_SUPER_ADMIN".equals(role)) {
                teacherPage = teacherRepository.searchAllTeachers(search, pageable);
            } else {
                // School admin can only search their school's teachers
                teacherPage = teacherRepository.searchTeachersBySchool(userSchoolId, search, pageable);
            }
        } else {
            // Filter-based listing
            if ("ROLE_SUPER_ADMIN".equals(role)) {
                teacherPage = teacherRepository.findTeachersWithFilters(
                    schoolId, status, subject, pageable
                );
            } else {
                // School admin can only see their school's teachers
                teacherPage = teacherRepository.findTeachersWithFilters(
                    userSchoolId, status, subject, pageable
                );
            }
        }
        
        Page<TeacherResponse> responsePage = teacherPage.map(teacherMapper::toResponse);
        return PaginatedResponse.from(responsePage);
    }

    @Override
    @Transactional
    public TeacherResponse updateTeacher(
            UUID teacherId, TeacherUpdateRequest request, 
            String role, UUID userId, UUID userSchoolId) {
        
        log.info("Updating teacher with ID: {}", teacherId);
        
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new TeacherNotFoundException("Teacher not found with ID: " + teacherId));
        
        // Role-based update validation
        if ("ROLE_TEACHER".equals(role)) {
            // Teacher can only update their own profile
            if (!teacher.getId().equals(userId)) {
                throw new UnauthorizedTeacherAccessException(
                    "Teachers can only update their own profile"
                );
            }
            // Teachers cannot update certain fields (handled by mapper)
        } else if ("ROLE_SCHOOL_ADMIN".equals(role)) {
            // School admin can only update teachers in their school
            if (!teacher.getSchoolId().equals(userSchoolId)) {
                throw new SchoolMismatchException(
                    "School admin can only update teachers in their own school"
                );
            }
        }
        // SUPER_ADMIN has full access
        
        // Validate email uniqueness if changed
        if (request.getEmail() != null && !request.getEmail().equals(teacher.getEmail())) {
            if (teacherRepository.existsByEmail(request.getEmail())) {
                throw new EmailAlreadyExistsException(
                    "Teacher with email " + request.getEmail() + " already exists"
                );
            }
        }
        
        // Validate phone uniqueness if changed
        if (request.getPhone() != null && !request.getPhone().equals(teacher.getPhone())) {
            if (teacherRepository.existsByPhone(request.getPhone())) {
                throw new PhoneAlreadyExistsException(
                    "Teacher with phone " + request.getPhone() + " already exists"
                );
            }
        }
        
        // Validate Aadhar uniqueness if changed
        if (request.getAadharNumber() != null && !request.getAadharNumber().equals(teacher.getAadharNumber())) {
            if (teacherRepository.existsByAadharNumber(request.getAadharNumber())) {
                throw new DuplicateEmployeeIdException(
                    "Teacher with Aadhar number " + request.getAadharNumber() + " already exists"
                );
            }
        }
        
        // Validate PAN uniqueness if changed
        if (request.getPanNumber() != null && !request.getPanNumber().equals(teacher.getPanNumber())) {
            if (teacherRepository.existsByPanNumber(request.getPanNumber())) {
                throw new DuplicateEmployeeIdException(
                    "Teacher with PAN number " + request.getPanNumber() + " already exists"
                );
            }
        }
        
        // Validate age if DOB is being updated
        if (request.getDob() != null) {
            int age = LocalDate.now().getYear() - request.getDob().getYear();
            if (age < 21) {
                throw new InvalidAgeException("Teacher must be at least 21 years old");
            }
        }
        
        // Update entity
        teacherMapper.updateEntityFromRequest(request, teacher);
        teacher.setUpdatedBy(userId);
        
        Teacher updatedTeacher = teacherRepository.save(teacher);
        log.info("Teacher updated successfully");
        
        return teacherMapper.toResponse(updatedTeacher);
    }

    @Override
    @Transactional
    public TeacherResponse updateStatus(
            UUID teacherId, TeacherStatusUpdateRequest request, 
            String role, UUID userSchoolId) {
        
        log.info("Updating teacher status for ID: {}", teacherId);
        
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new TeacherNotFoundException("Teacher not found with ID: " + teacherId));
        
        // Teachers cannot change status
        if ("ROLE_TEACHER".equals(role)) {
            throw new UnauthorizedTeacherAccessException("Teachers cannot change status");
        }
        
        // School admin can only change status for their school's teachers
        if ("ROLE_SCHOOL_ADMIN".equals(role)) {
            if (!teacher.getSchoolId().equals(userSchoolId)) {
                throw new SchoolMismatchException(
                    "School admin can only change status for teachers in their own school"
                );
            }
        }
        
        teacher.setStatus(request.getStatus());
        Teacher updatedTeacher = teacherRepository.save(teacher);
        
        log.info("Teacher status updated to: {}", request.getStatus());
        
        return teacherMapper.toResponse(updatedTeacher);
    }

    @Override
    @Transactional
    public void deleteTeacher(UUID teacherId, String role, UUID userSchoolId) {
        log.info("Deleting teacher with ID: {}", teacherId);
        
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new TeacherNotFoundException("Teacher not found with ID: " + teacherId));
        
        // Teachers cannot delete
        if ("ROLE_TEACHER".equals(role)) {
            throw new UnauthorizedTeacherAccessException("Teachers cannot delete accounts");
        }
        
        // School admin can only delete their school's teachers
        if ("ROLE_SCHOOL_ADMIN".equals(role)) {
            if (!teacher.getSchoolId().equals(userSchoolId)) {
                throw new SchoolMismatchException(
                    "School admin can only delete teachers in their own school"
                );
            }
        }
        
        // Soft delete
        teacher.setStatus(TeacherStatus.DELETED);
        teacherRepository.save(teacher);
        
        log.info("Teacher soft deleted successfully");
    }

    @Override
    public TeacherDashboardResponse getTeacherDashboard(UUID teacherId, UUID requestingUserId) {
        log.info("Fetching dashboard for teacher ID: {}", teacherId);
        
        // Verify teacher exists
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new TeacherNotFoundException("Teacher not found with ID: " + teacherId));
        
        // Only the teacher can view their own dashboard
        if (!teacher.getId().equals(requestingUserId)) {
            throw new UnauthorizedTeacherAccessException(
                "Teachers can only view their own dashboard"
            );
        }
        
        // Return dummy data as specified
        return TeacherDashboardResponse.builder()
                .classesAssigned(4)
                .totalStudents(160)
                .attendanceToday("89%")
                .upcomingAssignments(5)
                .recentGradesSubmitted(12)
                .build();
    }

    @Override
    public long getTeacherCountBySchool(UUID schoolId) {
        return teacherRepository.countBySchoolId(schoolId);
    }

    @Override
    public long getTeacherCountByStatus(TeacherStatus status) {
        return teacherRepository.countByStatus(status);
    }

    private void validateTeacherAccess(Teacher teacher, String role, UUID userId, UUID userSchoolId) {
        if ("ROLE_SUPER_ADMIN".equals(role)) {
            // Super admin can access any teacher
            return;
        }
        
        if ("ROLE_SCHOOL_ADMIN".equals(role)) {
            // School admin can only access teachers in their school
            if (!teacher.getSchoolId().equals(userSchoolId)) {
                throw new UnauthorizedTeacherAccessException(
                    "School admin can only access teachers in their own school"
                );
            }
            return;
        }
        
        if ("ROLE_TEACHER".equals(role)) {
            // Teacher can only access their own profile
            if (!teacher.getId().equals(userId)) {
                throw new UnauthorizedTeacherAccessException(
                    "Teachers can only access their own profile"
                );
            }
            return;
        }
        
        throw new UnauthorizedTeacherAccessException("Unauthorized access to teacher profile");
    }

    /**
     * Generate unique employee ID
     * Format: EMP{YEAR}{SEQUENCE}
     * Example: EMP202400001
     */
    private String generateEmployeeId() {
        String prefix = "EMP";
        String year = String.valueOf(LocalDate.now().getYear());
        long count = teacherRepository.count() + 1;
        String sequence = String.format("%05d", count);
        
        String employeeId = prefix + year + sequence;
        
        // Ensure uniqueness
        while (teacherRepository.existsByEmployeeId(employeeId)) {
            count++;
            sequence = String.format("%05d", count);
            employeeId = prefix + year + sequence;
        }
        
        log.debug("Generated employee ID: {}", employeeId);
        return employeeId;
    }

    /**
     * Generate unique teacher code
     * Format: TCH{YEAR}{SEQUENCE}
     * Example: TCH202400001
     */
    private String generateTeacherCode() {
        String prefix = "TCH";
        String year = String.valueOf(LocalDate.now().getYear());
        long count = teacherRepository.count() + 1;
        String sequence = String.format("%05d", count);
        
        String code = prefix + year + sequence;
        
        // Ensure uniqueness
        while (teacherRepository.existsByTeacherCode(code)) {
            count++;
            sequence = String.format("%05d", count);
            code = prefix + year + sequence;
        }
        
        log.debug("Generated teacher code: {}", code);
        return code;
    }
}

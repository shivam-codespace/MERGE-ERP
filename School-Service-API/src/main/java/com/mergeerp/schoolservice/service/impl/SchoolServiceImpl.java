package com.mergeerp.schoolservice.service.impl;

import com.mergeerp.schoolservice.dto.request.SchoolCreateRequest;
import com.mergeerp.schoolservice.dto.request.SchoolStatusUpdateRequest;
import com.mergeerp.schoolservice.dto.request.SchoolUpdateRequest;
import com.mergeerp.schoolservice.dto.response.PaginatedResponse;
import com.mergeerp.schoolservice.dto.response.SchoolDashboardResponse;
import com.mergeerp.schoolservice.dto.response.SchoolResponse;
import com.mergeerp.schoolservice.entity.School;
import com.mergeerp.schoolservice.enums.SchoolStatus;
import com.mergeerp.schoolservice.enums.SchoolType;
import com.mergeerp.schoolservice.exception.*;
import com.mergeerp.schoolservice.mapper.SchoolMapper;
import com.mergeerp.schoolservice.repository.SchoolRepository;
import com.mergeerp.schoolservice.service.SchoolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchoolServiceImpl implements SchoolService {

    private final SchoolRepository schoolRepository;
    private final SchoolMapper schoolMapper;

    @Override
    @Transactional
    public SchoolResponse createSchool(SchoolCreateRequest request, UUID createdBy) {
        log.info("Creating school with name: {}", request.getSchoolName());
        
        // Validate school name uniqueness
        if (schoolRepository.existsBySchoolNameIgnoreCase(request.getSchoolName())) {
            throw new DuplicateSchoolNameException(
                "School with name '" + request.getSchoolName() + "' already exists"
            );
        }
        
        // Map request to entity
        School school = schoolMapper.toEntity(request);
        
        // Set additional fields
        school.setSchoolCode(generateSchoolCode());
        school.setStatus(SchoolStatus.ACTIVE);
        school.setCreatedBy(createdBy);
        
        School savedSchool = schoolRepository.save(school);
        log.info("School created successfully with ID: {} and code: {}", savedSchool.getId(), savedSchool.getSchoolCode());
        
        // TODO: Trigger SchoolCreatedEvent (Kafka/Async)
        
        return schoolMapper.toResponse(savedSchool);
    }

    @Override
    public SchoolResponse getSchoolById(UUID schoolId, String role, UUID userSchoolId) {
        log.info("Fetching school with ID: {}", schoolId);
        
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + schoolId));
        
        // Role-based access control
        validateSchoolAccess(school, role, userSchoolId);
        
        return schoolMapper.toResponse(school);
    }

    @Override
    public PaginatedResponse<SchoolResponse> getAllSchools(
            int page, int size, String role, UUID userSchoolId,
            SchoolStatus status, SchoolType schoolType, String city, String search, String sortBy) {
        
        log.info("Listing schools - role: {}, page: {}, size: {}", role, page, size);
        
        // Determine sort order
        Sort sort = "oldest".equalsIgnoreCase(sortBy) 
                ? Sort.by("createdAt").ascending() 
                : Sort.by("createdAt").descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<School> schoolPage;
        
        // Role-based filtering
        if ("ROLE_SCHOOL_ADMIN".equals(role)) {
            // School admin can only see their own school
            if (userSchoolId == null) {
                throw new UnauthorizedSchoolAccessException("School admin must have a school assigned");
            }
            School school = schoolRepository.findById(userSchoolId)
                    .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + userSchoolId));
            schoolPage = Page.of(Arrays.asList(school), pageable, 1);
        } else if ("ROLE_SUPER_ADMIN".equals(role)) {
            // Super admin can see all schools
            if (search != null && !search.trim().isEmpty()) {
                schoolPage = schoolRepository.searchSchools(search, pageable);
            } else {
                schoolPage = schoolRepository.findSchoolsWithFilters(status, schoolType, city, pageable);
            }
        } else {
            throw new UnauthorizedSchoolAccessException("Unauthorized access to school data");
        }
        
        Page<SchoolResponse> responsePage = schoolPage.map(schoolMapper::toResponse);
        return PaginatedResponse.from(responsePage);
    }

    @Override
    @Transactional
    public SchoolResponse updateSchool(UUID schoolId, SchoolUpdateRequest request, String role, UUID userSchoolId) {
        log.info("Updating school with ID: {}", schoolId);
        
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + schoolId));
        
        // Role-based update validation
        if ("ROLE_SCHOOL_ADMIN".equals(role)) {
            // School admin can only update their own school
            if (!school.getId().equals(userSchoolId)) {
                throw new UnauthorizedSchoolAccessException(
                    "School admin can only update their own school"
                );
            }
            // School admin has limited update rights (cannot update status, schoolCode, adminId)
        }
        // SUPER_ADMIN has full access
        
        // Validate school name uniqueness if changed
        if (request.getSchoolName() != null && !request.getSchoolName().equalsIgnoreCase(school.getSchoolName())) {
            if (schoolRepository.existsBySchoolNameIgnoreCase(request.getSchoolName())) {
                throw new DuplicateSchoolNameException(
                    "School with name '" + request.getSchoolName() + "' already exists"
                );
            }
        }
        
        // Update entity
        schoolMapper.updateEntityFromRequest(request, school);
        
        School updatedSchool = schoolRepository.save(school);
        log.info("School updated successfully");
        
        return schoolMapper.toResponse(updatedSchool);
    }

    @Override
    @Transactional
    public SchoolResponse updateSchoolStatus(UUID schoolId, SchoolStatusUpdateRequest request) {
        log.info("Updating school status for ID: {}", schoolId);
        
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + schoolId));
        
        school.setStatus(request.getStatus());
        School updatedSchool = schoolRepository.save(school);
        
        log.info("School status updated to: {}", request.getStatus());
        
        return schoolMapper.toResponse(updatedSchool);
    }

    @Override
    @Transactional
    public void deleteSchool(UUID schoolId) {
        log.info("Deleting school with ID: {}", schoolId);
        
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + schoolId));
        
        // Soft delete
        school.setStatus(SchoolStatus.DELETED);
        schoolRepository.save(school);
        
        log.info("School soft deleted successfully");
    }

    @Override
    @Transactional
    public SchoolResponse assignAdminToSchool(UUID schoolId, UUID adminId) {
        log.info("Assigning admin {} to school {}", adminId, schoolId);
        
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + schoolId));
        
        // TODO: Validate user is a School Admin via Feign client
        
        school.setAdminId(adminId);
        School updatedSchool = schoolRepository.save(school);
        
        log.info("Admin assigned successfully");
        
        // TODO: Trigger SchoolAdminAssignedEvent (Kafka/Async)
        
        return schoolMapper.toResponse(updatedSchool);
    }

    @Override
    public SchoolDashboardResponse getSchoolDashboard(UUID schoolId, String role, UUID userSchoolId) {
        log.info("Fetching dashboard for school ID: {}", schoolId);
        
        // Verify school exists
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new SchoolNotFoundException("School not found with ID: " + schoolId));
        
        // Role-based access control
        validateSchoolAccess(school, role, userSchoolId);
        
        // Return dummy data as specified
        return SchoolDashboardResponse.builder()
                .totalTeachers(25)
                .totalStudents(430)
                .totalParents(380)
                .activeClasses(18)
                .todayAttendance("92%")
                .recentAnnouncements(Arrays.asList(
                    "Holiday on Friday",
                    "New academic session begins next month"
                ))
                .build();
    }

    @Override
    public long getSchoolCountByStatus(SchoolStatus status) {
        return schoolRepository.countByStatus(status);
    }

    @Override
    public long getSchoolCountByType(SchoolType schoolType) {
        return schoolRepository.countBySchoolType(schoolType);
    }

    private void validateSchoolAccess(School school, String role, UUID userSchoolId) {
        if ("ROLE_SUPER_ADMIN".equals(role)) {
            // Super admin can access any school
            return;
        }
        
        if ("ROLE_SCHOOL_ADMIN".equals(role)) {
            // School admin can only access their own school
            if (!school.getId().equals(userSchoolId)) {
                throw new UnauthorizedSchoolAccessException(
                    "School admin can only access their own school"
                );
            }
            return;
        }
        
        throw new UnauthorizedSchoolAccessException("Unauthorized access to school data");
    }

    private String generateSchoolCode() {
        String prefix = "SCH";
        String year = String.valueOf(LocalDate.now().getYear());
        long count = schoolRepository.count() + 1;
        String sequence = String.format("%05d", count);
        
        String code = prefix + year + sequence;
        
        // Ensure uniqueness
        while (schoolRepository.existsBySchoolCode(code)) {
            count++;
            sequence = String.format("%05d", count);
            code = prefix + year + sequence;
        }
        
        return code;
    }
}

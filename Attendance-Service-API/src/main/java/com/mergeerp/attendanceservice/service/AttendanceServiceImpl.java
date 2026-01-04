package com.mergeerp.attendanceservice.service;

import com.mergeerp.attendanceservice.dto.request.AttendanceMarkRequest;
import com.mergeerp.attendanceservice.dto.request.AttendanceUpdateRequest;
import com.mergeerp.attendanceservice.dto.request.StudentAttendanceRequest;
import com.mergeerp.attendanceservice.dto.response.*;
import com.mergeerp.attendanceservice.entity.Attendance;
import com.mergeerp.attendanceservice.enums.AttendanceStatus;
import com.mergeerp.attendanceservice.exception.*;
import com.mergeerp.attendanceservice.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AttendanceServiceImpl implements AttendanceService {
    
    private final AttendanceRepository attendanceRepository;
    
    @Override
    public AttendanceMarkResponse markAttendance(AttendanceMarkRequest request, UUID teacherId, UUID schoolId) {
        log.info("Marking attendance for class: {}, section: {}, date: {}", 
                 request.getClassId(), request.getSectionId(), request.getDate());
        
        // Check if attendance already marked
        if (attendanceRepository.existsByClassIdAndSectionIdAndDate(
                request.getClassId(), request.getSectionId(), request.getDate())) {
            throw new AttendanceAlreadyMarkedException(
                "Attendance already marked for this class/section on " + request.getDate());
        }
        
        // Validate date is not in future
        if (request.getDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot mark attendance for future dates");
        }
        
        // Create attendance records for all students
        List<Attendance> attendanceRecords = new ArrayList<>();
        for (StudentAttendanceRequest studentReq : request.getStudents()) {
            Attendance attendance = Attendance.builder()
                    .studentId(studentReq.getStudentId())
                    .teacherId(teacherId)
                    .classId(request.getClassId())
                    .sectionId(request.getSectionId())
                    .schoolId(schoolId)
                    .date(request.getDate())
                    .status(studentReq.getStatus())
                    .remarks(studentReq.getRemarks())
                    .correction(false)
                    .build();
            attendanceRecords.add(attendance);
        }
        
        List<Attendance> savedRecords = attendanceRepository.saveAll(attendanceRecords);
        log.info("Attendance marked successfully for {} students", savedRecords.size());
        
        return AttendanceMarkResponse.builder()
                .classId(request.getClassId())
                .sectionId(request.getSectionId())
                .date(request.getDate())
                .totalStudents(request.getStudents().size())
                .markedCount(savedRecords.size())
                .message("Attendance marked successfully")
                .attendanceRecords(savedRecords.stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList()))
                .build();
    }

    @Override
    public AttendanceResponse updateAttendance(UUID attendanceId, AttendanceUpdateRequest request, UUID teacherId) {
        log.info("Updating attendance: {} by teacher: {}", attendanceId, teacherId);
        
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new AttendanceNotFoundException("Attendance record not found"));
        
        // Verify teacher is the one who marked it
        if (!attendance.getTeacherId().equals(teacherId)) {
            throw new UnauthorizedAttendanceAccessException(
                "You are not authorized to update this attendance record");
        }
        
        attendance.setStatus(request.getStatus());
        if (request.getRemarks() != null) {
            attendance.setRemarks(request.getRemarks());
        }
        if (request.getCorrection() != null) {
            attendance.setCorrection(request.getCorrection());
        }
        
        Attendance updated = attendanceRepository.save(attendance);
        log.info("Attendance updated successfully: {}", attendanceId);
        
        return mapToResponse(updated);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByStudent(UUID studentId, LocalDate fromDate, LocalDate toDate,
                                                            String role, UUID requestingUserId, UUID requestingSchoolId) {
        log.info("Fetching attendance for student: {} from {} to {}", studentId, fromDate, toDate);
        
        // Role-based access control
        validateStudentAccess(studentId, role, requestingUserId);
        
        List<Attendance> attendanceList = attendanceRepository.findByStudentIdAndDateBetween(
                studentId, fromDate, toDate);
        
        return attendanceList.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getClassAttendance(UUID classId, UUID sectionId, LocalDate date,
                                                        String role, UUID requestingUserId, UUID requestingSchoolId) {
        log.info("Fetching class attendance for class: {}, section: {}, date: {}", classId, sectionId, date);
        
        List<Attendance> attendanceList = attendanceRepository.findByClassIdAndSectionIdAndDate(
                classId, sectionId, date);
        
        return attendanceList.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceDailyReportResponse getDailyReport(UUID schoolId, LocalDate date,
                                                        String role, UUID requestingSchoolId) {
        log.info("Generating daily report for school: {}, date: {}", schoolId, date);
        
        // Validate school access
        if ("SCHOOL_ADMIN".equals(role) && !schoolId.equals(requestingSchoolId)) {
            throw new UnauthorizedAttendanceAccessException("You can only view your own school's reports");
        }
        
        long totalStudents = attendanceRepository.countBySchoolIdAndDate(schoolId, date);
        long presentCount = attendanceRepository.countBySchoolIdAndDateAndStatus(schoolId, date, AttendanceStatus.PRESENT);
        long absentCount = attendanceRepository.countBySchoolIdAndDateAndStatus(schoolId, date, AttendanceStatus.ABSENT);
        long lateCount = attendanceRepository.countBySchoolIdAndDateAndStatus(schoolId, date, AttendanceStatus.LATE);
        long halfDayCount = attendanceRepository.countBySchoolIdAndDateAndStatus(schoolId, date, AttendanceStatus.HALF_DAY);
        
        double percentage = totalStudents > 0 ? (presentCount * 100.0 / totalStudents) : 0.0;
        
        return AttendanceDailyReportResponse.builder()
                .schoolId(schoolId)
                .date(date)
                .totalStudents(totalStudents)
                .presentCount(presentCount)
                .absentCount(absentCount)
                .lateCount(lateCount)
                .halfDayCount(halfDayCount)
                .attendancePercentage(Math.round(percentage * 100.0) / 100.0)
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public AttendanceMonthlyStudentReportResponse getMonthlyStudentReport(UUID studentId, int month, int year,
                                                                           String role, UUID requestingUserId) {
        log.info("Generating monthly report for student: {}, month: {}, year: {}", studentId, month, year);
        
        validateStudentAccess(studentId, role, requestingUserId);
        
        List<Attendance> monthlyAttendance = attendanceRepository.findMonthlyStudentAttendance(studentId, month, year);
        
        long presentDays = monthlyAttendance.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
        long absentDays = monthlyAttendance.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
        long lateDays = monthlyAttendance.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count();
        long halfDays = monthlyAttendance.stream().filter(a -> a.getStatus() == AttendanceStatus.HALF_DAY).count();
        
        int totalDays = monthlyAttendance.size();
        double percentage = totalDays > 0 ? (presentDays * 100.0 / totalDays) : 0.0;
        
        return AttendanceMonthlyStudentReportResponse.builder()
                .studentId(studentId)
                .month(month)
                .year(year)
                .totalDays(totalDays)
                .presentDays(presentDays)
                .absentDays(absentDays)
                .lateDays(lateDays)
                .halfDays(halfDays)
                .attendancePercentage(Math.round(percentage * 100.0) / 100.0)
                .dailyRecords(monthlyAttendance.stream().map(this::mapToResponse).collect(Collectors.toList()))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceMonthlyClassReportResponse getMonthlyClassReport(UUID classId, UUID sectionId,
                                                                       int month, int year) {
        log.info("Generating monthly class report for class: {}, section: {}, month: {}, year: {}",
                 classId, sectionId, month, year);
        
        List<Attendance> monthlyAttendance = attendanceRepository.findMonthlyClassAttendance(
                classId, sectionId, month, year);
        
        // Group by student
        Map<UUID, List<Attendance>> studentAttendanceMap = monthlyAttendance.stream()
                .collect(Collectors.groupingBy(Attendance::getStudentId));
        
        List<AttendanceMonthlyClassReportResponse.StudentMonthlyAttendance> studentAttendances = new ArrayList<>();
        double totalPercentage = 0.0;
        
        for (Map.Entry<UUID, List<Attendance>> entry : studentAttendanceMap.entrySet()) {
            List<Attendance> studentRecords = entry.getValue();
            long presentDays = studentRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
            long absentDays = studentRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
            long lateDays = studentRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count();
            long halfDays = studentRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.HALF_DAY).count();
            
            int totalDays = studentRecords.size();
            double percentage = totalDays > 0 ? (presentDays * 100.0 / totalDays) : 0.0;
            totalPercentage += percentage;
            
            studentAttendances.add(AttendanceMonthlyClassReportResponse.StudentMonthlyAttendance.builder()
                    .studentId(entry.getKey())
                    .presentDays(presentDays)
                    .absentDays(absentDays)
                    .lateDays(lateDays)
                    .halfDays(halfDays)
                    .attendancePercentage(Math.round(percentage * 100.0) / 100.0)
                    .build());
        }
        
        double averagePercentage = !studentAttendances.isEmpty() ? 
                totalPercentage / studentAttendances.size() : 0.0;
        
        YearMonth yearMonth = YearMonth.of(year, month);
        int totalDays = yearMonth.lengthOfMonth();
        
        return AttendanceMonthlyClassReportResponse.builder()
                .classId(classId)
                .sectionId(sectionId)
                .month(month)
                .year(year)
                .totalDays(totalDays)
                .totalStudents((long) studentAttendances.size())
                .averageAttendancePercentage(Math.round(averagePercentage * 100.0) / 100.0)
                .studentAttendances(studentAttendances)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public SchoolAttendanceDashboardResponse getSchoolDashboard(UUID schoolId, String role, UUID requestingSchoolId) {
        log.info("Generating school dashboard for school: {}", schoolId);
        
        if ("SCHOOL_ADMIN".equals(role) && !schoolId.equals(requestingSchoolId)) {
            throw new UnauthorizedAttendanceAccessException("You can only view your own school's dashboard");
        }
        
        LocalDate today = LocalDate.now();
        long totalStudents = attendanceRepository.countBySchoolIdAndDate(schoolId, today);
        long presentToday = attendanceRepository.countBySchoolIdAndDateAndStatus(schoolId, today, AttendanceStatus.PRESENT);
        long absentToday = attendanceRepository.countBySchoolIdAndDateAndStatus(schoolId, today, AttendanceStatus.ABSENT);
        
        double todayPercentage = totalStudents > 0 ? (presentToday * 100.0 / totalStudents) : 0.0;
        
        // Calculate weekly average (last 7 days)
        LocalDate weekAgo = today.minusDays(7);
        List<Attendance> weeklyAttendance = attendanceRepository.findBySchoolIdAndDateBetween(schoolId, weekAgo, today);
        double weeklyPercentage = calculateAveragePercentage(weeklyAttendance);
        
        // Calculate monthly average
        LocalDate monthStart = today.withDayOfMonth(1);
        List<Attendance> monthlyAttendance = attendanceRepository.findBySchoolIdAndDateBetween(schoolId, monthStart, today);
        double monthlyPercentage = calculateAveragePercentage(monthlyAttendance);
        
        return SchoolAttendanceDashboardResponse.builder()
                .schoolId(schoolId)
                .today(today)
                .totalStudents(totalStudents)
                .presentToday(presentToday)
                .absentToday(absentToday)
                .todayAttendancePercentage(Math.round(todayPercentage * 100.0) / 100.0)
                .weeklyAveragePercentage(Math.round(weeklyPercentage * 100.0) / 100.0)
                .monthlyAveragePercentage(Math.round(monthlyPercentage * 100.0) / 100.0)
                .totalClassesMarked(0L) // TODO: Implement class counting
                .pendingClasses(0L) // TODO: Implement pending class counting
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public TeacherAttendanceDashboardResponse getTeacherDashboard(UUID teacherId, UUID requestingUserId) {
        log.info("Generating teacher dashboard for teacher: {}", teacherId);
        
        if (!teacherId.equals(requestingUserId)) {
            throw new UnauthorizedAttendanceAccessException("You can only view your own dashboard");
        }
        
        LocalDate today = LocalDate.now();
        List<Attendance> todayAttendance = attendanceRepository.findByTeacherIdAndDate(teacherId, today);
        
        // Group by class/section
        Map<String, List<Attendance>> classGroups = todayAttendance.stream()
                .collect(Collectors.groupingBy(a -> a.getClassId() + "-" + a.getSectionId()));
        
        return TeacherAttendanceDashboardResponse.builder()
                .teacherId(teacherId)
                .today(today)
                .totalClassesAssigned(0) // TODO: Get from teacher service
                .classesMarkedToday(classGroups.size())
                .pendingClasses(0) // TODO: Calculate
                .classSummaries(new ArrayList<>()) // TODO: Build summaries
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentAttendanceDashboardResponse getStudentDashboard(UUID studentId, String role, UUID requestingUserId) {
        log.info("Generating student dashboard for student: {}", studentId);
        
        validateStudentAccess(studentId, role, requestingUserId);
        
        LocalDate today = LocalDate.now();
        Optional<Attendance> todayAttendance = attendanceRepository.findByStudentIdAndDate(studentId, today);
        
        // Monthly stats
        int currentMonth = today.getMonthValue();
        int currentYear = today.getYear();
        List<Attendance> monthlyAttendance = attendanceRepository.findMonthlyStudentAttendance(
                studentId, currentMonth, currentYear);
        
        long presentDaysThisMonth = monthlyAttendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
        long absentDaysThisMonth = monthlyAttendance.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
        
        double monthlyPercentage = !monthlyAttendance.isEmpty() ? 
                (presentDaysThisMonth * 100.0 / monthlyAttendance.size()) : 0.0;
        
        // Yearly stats
        LocalDate yearStart = LocalDate.of(currentYear, 1, 1);
        List<Attendance> yearlyAttendance = attendanceRepository.findByStudentIdAndDateBetween(
                studentId, yearStart, today);
        double yearlyPercentage = calculateAveragePercentage(yearlyAttendance);
        
        // Recent attendance (last 10 days)
        LocalDate tenDaysAgo = today.minusDays(10);
        List<Attendance> recentAttendance = attendanceRepository.findByStudentIdAndDateBetween(
                studentId, tenDaysAgo, today);
        
        return StudentAttendanceDashboardResponse.builder()
                .studentId(studentId)
                .today(today)
                .todayStatus(todayAttendance.map(a -> a.getStatus().name()).orElse("NOT_MARKED"))
                .totalDaysThisMonth((long) monthlyAttendance.size())
                .presentDaysThisMonth(presentDaysThisMonth)
                .absentDaysThisMonth(absentDaysThisMonth)
                .monthlyAttendancePercentage(Math.round(monthlyPercentage * 100.0) / 100.0)
                .yearlyAttendancePercentage(Math.round(yearlyPercentage * 100.0) / 100.0)
                .recentAttendance(recentAttendance.stream().map(this::mapToResponse).collect(Collectors.toList()))
                .build();
    }
    
    // Helper methods
    
    private void validateStudentAccess(UUID studentId, String role, UUID requestingUserId) {
        if ("STUDENT".equals(role) && !studentId.equals(requestingUserId)) {
            throw new UnauthorizedAttendanceAccessException("You can only view your own attendance");
        }
        // TODO: Add parent validation - check if requesting parent has this student as child
    }
    
    private double calculateAveragePercentage(List<Attendance> attendanceList) {
        if (attendanceList.isEmpty()) {
            return 0.0;
        }
        long presentCount = attendanceList.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
        return (presentCount * 100.0 / attendanceList.size());
    }
    
    private AttendanceResponse mapToResponse(Attendance attendance) {
        return AttendanceResponse.builder()
                .attendanceId(attendance.getAttendanceId())
                .studentId(attendance.getStudentId())
                .teacherId(attendance.getTeacherId())
                .classId(attendance.getClassId())
                .sectionId(attendance.getSectionId())
                .schoolId(attendance.getSchoolId())
                .date(attendance.getDate())
                .status(attendance.getStatus().name())
                .remarks(attendance.getRemarks())
                .correction(attendance.getCorrection())
                .createdAt(attendance.getCreatedAt())
                .updatedAt(attendance.getUpdatedAt())
                .build();
    }
}

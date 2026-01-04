package com.mergeerp.attendanceservice.repository;

import com.mergeerp.attendanceservice.entity.Attendance;
import com.mergeerp.attendanceservice.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {
    
    // Check if attendance already marked for class/section on a date
    boolean existsByClassIdAndSectionIdAndDate(UUID classId, UUID sectionId, LocalDate date);
    
    // Check if attendance exists for a student on a date
    boolean existsByStudentIdAndDate(UUID studentId, LocalDate date);
    
    // Find attendance by student and date
    Optional<Attendance> findByStudentIdAndDate(UUID studentId, LocalDate date);
    
    // Find by student and date range
    List<Attendance> findByStudentIdAndDateBetween(UUID studentId, LocalDate from, LocalDate to);
    
    // Find by class, section, and date
    List<Attendance> findByClassIdAndSectionIdAndDate(UUID classId, UUID sectionId, LocalDate date);
    
    // Find by school and date
    List<Attendance> findBySchoolIdAndDate(UUID schoolId, LocalDate date);
    
    // Find by school and date range
    List<Attendance> findBySchoolIdAndDateBetween(UUID schoolId, LocalDate from, LocalDate to);
    
    // Monthly student attendance
    @Query("SELECT a FROM Attendance a WHERE a.studentId = :studentId " +
           "AND MONTH(a.date) = :month AND YEAR(a.date) = :year ORDER BY a.date")
    List<Attendance> findMonthlyStudentAttendance(
        @Param("studentId") UUID studentId,
        @Param("month") int month,
        @Param("year") int year
    );
    
    // Monthly class attendance
    @Query("SELECT a FROM Attendance a WHERE a.classId = :classId AND a.sectionId = :sectionId " +
           "AND MONTH(a.date) = :month AND YEAR(a.date) = :year ORDER BY a.date, a.studentId")
    List<Attendance> findMonthlyClassAttendance(
        @Param("classId") UUID classId,
        @Param("sectionId") UUID sectionId,
        @Param("month") int month,
        @Param("year") int year
    );
    
    // Count by status
    long countBySchoolIdAndDateAndStatus(UUID schoolId, LocalDate date, AttendanceStatus status);
    
    // Count total students marked on a date
    long countBySchoolIdAndDate(UUID schoolId, LocalDate date);
    
    // Find by teacher and date
    List<Attendance> findByTeacherIdAndDate(UUID teacherId, LocalDate date);
}

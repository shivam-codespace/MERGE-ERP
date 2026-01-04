package com.mergeerp.utilsservice.service.impl;

import com.mergeerp.utilsservice.client.SchoolServiceClient;
import com.mergeerp.utilsservice.dto.request.TimeTableRequest;
import com.mergeerp.utilsservice.dto.response.TimeTableResponse;
import com.mergeerp.utilsservice.entity.TimeTable;
import com.mergeerp.utilsservice.exception.TimeTableClashException;
import com.mergeerp.utilsservice.exception.UnauthorizedAccessException;
import com.mergeerp.utilsservice.repository.TimeTableRepository;
import com.mergeerp.utilsservice.service.TimeTableService;
import com.mergeerp.utilsservice.util.ExcelGenerator;
import com.mergeerp.utilsservice.util.PDFGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TimeTableServiceImpl implements TimeTableService {
    
    private final TimeTableRepository timeTableRepository;
    private final SchoolServiceClient schoolServiceClient;
    private final PDFGenerator pdfGenerator;
    private final ExcelGenerator excelGenerator;
    
    @Override
    @Transactional
    public TimeTableResponse generateTimeTable(TimeTableRequest request, UUID userId, String role) {
        log.info("Generating timetable for class: {}", request.getClassId());
        
        // Validate permissions
        if (!role.equals("SUPER_ADMIN") && !role.equals("SCHOOL_ADMIN")) {
            throw new UnauthorizedAccessException("Only admins can generate timetables");
        }
        
        // Validate school and class
        try {
            schoolServiceClient.getSchoolById(request.getSchoolId());
            schoolServiceClient.getClassById(request.getSchoolId(), request.getClassId());
        } catch (Exception e) {
            throw new RuntimeException("Invalid school or class ID");
        }
        
        List<TimeTable> timeTables = new ArrayList<>();
        
        for (TimeTableRequest.TimeTableEntry entry : request.getEntries()) {
            // Check for teacher clashes
            List<TimeTable> teacherClashes = timeTableRepository.findTeacherClashes(
                request.getSchoolId(),
                entry.getTeacherId(),
                entry.getDayOfWeek(),
                entry.getStartTime(),
                entry.getEndTime(),
                request.getAcademicYear()
            );
            
            if (!teacherClashes.isEmpty()) {
                throw new TimeTableClashException(
                    "Teacher " + entry.getTeacherName() + " has a clash on " + 
                    entry.getDayOfWeek() + " at " + entry.getStartTime()
                );
            }
            
            // Check for room clashes if room is specified
            if (entry.getRoomNumber() != null) {
                List<TimeTable> roomClashes = timeTableRepository.findRoomClashes(
                    request.getSchoolId(),
                    entry.getRoomNumber(),
                    entry.getDayOfWeek(),
                    entry.getStartTime(),
                    entry.getEndTime(),
                    request.getAcademicYear()
                );
                
                if (!roomClashes.isEmpty()) {
                    throw new TimeTableClashException(
                        "Room " + entry.getRoomNumber() + " is already booked on " + 
                        entry.getDayOfWeek() + " at " + entry.getStartTime()
                    );
                }
            }
            
            TimeTable timeTable = TimeTable.builder()
                .schoolId(request.getSchoolId())
                .classId(request.getClassId())
                .section(request.getSection())
                .dayOfWeek(entry.getDayOfWeek())
                .startTime(entry.getStartTime())
                .endTime(entry.getEndTime())
                .subjectId(entry.getSubjectId())
                .subjectName(entry.getSubjectName())
                .teacherId(entry.getTeacherId())
                .teacherName(entry.getTeacherName())
                .roomNumber(entry.getRoomNumber())
                .academicYear(request.getAcademicYear())
                .semester(request.getSemester())
                .status("ACTIVE")
                .build();
            
            timeTables.add(timeTable);
        }
        
        List<TimeTable> savedTimeTables = timeTableRepository.saveAll(timeTables);
        log.info("Timetable generated successfully with {} entries", savedTimeTables.size());
        
        return buildTimeTableResponse(savedTimeTables);
    }
    
    @Override
    public TimeTableResponse getTimeTableByClass(UUID schoolId, UUID classId, String section, String academicYear) {
        log.info("Fetching timetable for class: {}", classId);
        
        List<TimeTable> timeTables = timeTableRepository.findBySchoolIdAndClassIdAndSectionAndAcademicYear(
            schoolId, classId, section, academicYear
        );
        
        return buildTimeTableResponse(timeTables);
    }
    
    @Override
    public TimeTableResponse getTimeTableByTeacher(UUID schoolId, UUID teacherId, String academicYear) {
        log.info("Fetching timetable for teacher: {}", teacherId);
        
        List<TimeTable> timeTables = timeTableRepository.findBySchoolIdAndTeacherIdAndAcademicYear(
            schoolId, teacherId, academicYear
        );
        
        return buildTimeTableResponse(timeTables);
    }
    
    @Override
    public byte[] downloadTimeTable(UUID classId, String format) {
        log.info("Downloading timetable for class: {} in format: {}", classId, format);
        
        // Fetch timetable data
        List<TimeTable> timeTables = timeTableRepository.findAll().stream()
            .filter(tt -> tt.getClassId().equals(classId))
            .collect(Collectors.toList());
        
        Map<String, Object> data = new HashMap<>();
        data.put("className", "Class Name"); // Fetch from school service
        data.put("entries", timeTables.stream().map(tt -> {
            Map<String, Object> entry = new HashMap<>();
            entry.put("dayOfWeek", tt.getDayOfWeek());
            entry.put("startTime", tt.getStartTime().toString());
            entry.put("endTime", tt.getEndTime().toString());
            entry.put("subjectName", tt.getSubjectName());
            entry.put("teacherName", tt.getTeacherName());
            entry.put("roomNumber", tt.getRoomNumber());
            return entry;
        }).collect(Collectors.toList()));
        
        if ("EXCEL".equalsIgnoreCase(format)) {
            return excelGenerator.generateTimeTableExcel(data);
        } else {
            // PDF generation would go here
            throw new UnsupportedOperationException("PDF format not yet implemented for timetable");
        }
    }
    
    private TimeTableResponse buildTimeTableResponse(List<TimeTable> timeTables) {
        if (timeTables.isEmpty()) {
            return TimeTableResponse.builder()
                .entries(Collections.emptyList())
                .build();
        }
        
        TimeTable first = timeTables.get(0);
        
        List<TimeTableResponse.TimeTableEntry> entries = timeTables.stream()
            .map(tt -> TimeTableResponse.TimeTableEntry.builder()
                .id(tt.getId())
                .dayOfWeek(tt.getDayOfWeek())
                .startTime(tt.getStartTime())
                .endTime(tt.getEndTime())
                .subjectId(tt.getSubjectId())
                .subjectName(tt.getSubjectName())
                .teacherId(tt.getTeacherId())
                .teacherName(tt.getTeacherName())
                .roomNumber(tt.getRoomNumber())
                .status(tt.getStatus())
                .build())
            .collect(Collectors.toList());
        
        return TimeTableResponse.builder()
            .id(first.getId())
            .schoolId(first.getSchoolId())
            .classId(first.getClassId())
            .section(first.getSection())
            .academicYear(first.getAcademicYear())
            .semester(first.getSemester())
            .entries(entries)
            .build();
    }
}

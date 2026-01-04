package com.mergeerp.utilsservice.service;

import com.mergeerp.utilsservice.dto.request.TimeTableRequest;
import com.mergeerp.utilsservice.dto.response.TimeTableResponse;

import java.util.UUID;

public interface TimeTableService {
    TimeTableResponse generateTimeTable(TimeTableRequest request, UUID userId, String role);
    TimeTableResponse getTimeTableByClass(UUID schoolId, UUID classId, String section, String academicYear);
    TimeTableResponse getTimeTableByTeacher(UUID schoolId, UUID teacherId, String academicYear);
    byte[] downloadTimeTable(UUID classId, String format);
}

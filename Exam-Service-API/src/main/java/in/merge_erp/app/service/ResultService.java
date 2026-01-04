package in.merge_erp.app.service;

import in.merge_erp.app.dto.response.ClassResultSummaryResponse;
import in.merge_erp.app.dto.response.StudentResultResponse;

import java.util.UUID;

public interface ResultService {
    StudentResultResponse getStudentResult(UUID studentId, UUID examId, String role, UUID userId);
    ClassResultSummaryResponse getClassResult(UUID classId, UUID sectionId, UUID examId, String role, UUID userSchoolId);
}

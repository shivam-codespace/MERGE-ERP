package in.merge_erp.app.service;

import in.merge_erp.app.dto.request.ExamCreateRequest;
import in.merge_erp.app.dto.request.ExamTimetableRequest;
import in.merge_erp.app.dto.response.ExamResponse;
import in.merge_erp.app.dto.response.ExamTimetableResponse;
import in.merge_erp.app.enums.ExamStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ExamService {
    ExamResponse createExam(ExamCreateRequest request, UUID createdBy, UUID schoolId);
    ExamResponse updateExam(UUID examId, ExamCreateRequest request, UUID schoolId);
    ExamResponse publishExam(UUID examId, UUID schoolId);
    ExamResponse getExamById(UUID examId, UUID schoolId);
    Page<ExamResponse> listExams(UUID schoolId, ExamStatus status, String academicYear, Pageable pageable);
    void deleteExam(UUID examId, UUID schoolId);
    List<ExamTimetableResponse> createTimetable(UUID examId, List<ExamTimetableRequest> requests, UUID schoolId);
    List<ExamTimetableResponse> getTimetable(UUID examId, UUID classId, UUID sectionId);
}

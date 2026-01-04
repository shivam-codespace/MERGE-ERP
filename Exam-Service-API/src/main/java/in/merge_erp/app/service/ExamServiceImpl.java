package in.merge_erp.app.service;

import in.merge_erp.app.dto.request.ExamCreateRequest;
import in.merge_erp.app.dto.request.ExamTimetableRequest;
import in.merge_erp.app.dto.response.ExamResponse;
import in.merge_erp.app.dto.response.ExamTimetableResponse;
import in.merge_erp.app.entity.Exam;
import in.merge_erp.app.entity.ExamTimetable;
import in.merge_erp.app.enums.ExamStatus;
import in.merge_erp.app.exception.ExamNotFoundException;
import in.merge_erp.app.exception.InvalidMarksException;
import in.merge_erp.app.repository.ExamRepository;
import in.merge_erp.app.repository.ExamTimetableRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExamServiceImpl implements ExamService {
    
    private final ExamRepository examRepository;
    private final ExamTimetableRepository timetableRepository;
    
    public ExamServiceImpl(ExamRepository examRepository, ExamTimetableRepository timetableRepository) {
        this.examRepository = examRepository;
        this.timetableRepository = timetableRepository;
    }
    
    @Override
    public ExamResponse createExam(ExamCreateRequest request, UUID createdBy, UUID schoolId) {
        // Validate dates
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new InvalidMarksException("Start date cannot be after end date");
        }
        
        // Check for duplicate
        if (examRepository.existsBySchoolIdAndExamNameAndAcademicYear(
                schoolId, request.getExamName(), request.getAcademicYear())) {
            throw new InvalidMarksException("Exam with this name already exists for the academic year");
        }
        
        Exam exam = Exam.builder()
                .schoolId(schoolId)
                .examName(request.getExamName())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .academicYear(request.getAcademicYear())
                .status(ExamStatus.UPCOMING)
                .build();
        
        exam = examRepository.save(exam);
        return mapToResponse(exam);
    }
    
    @Override
    public ExamResponse updateExam(UUID examId, ExamCreateRequest request, UUID schoolId) {
        Exam exam = examRepository.findByExamIdAndSchoolId(examId, schoolId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found"));
        
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new InvalidMarksException("Start date cannot be after end date");
        }
        
        exam.setExamName(request.getExamName());
        exam.setDescription(request.getDescription());
        exam.setStartDate(request.getStartDate());
        exam.setEndDate(request.getEndDate());
        exam.setAcademicYear(request.getAcademicYear());
        
        exam = examRepository.save(exam);
        return mapToResponse(exam);
    }
    
    @Override
    public ExamResponse publishExam(UUID examId, UUID schoolId) {
        Exam exam = examRepository.findByExamIdAndSchoolId(examId, schoolId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found"));
        
        exam.setStatus(ExamStatus.PUBLISHED);
        exam = examRepository.save(exam);
        return mapToResponse(exam);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ExamResponse getExamById(UUID examId, UUID schoolId) {
        Exam exam = examRepository.findByExamIdAndSchoolId(examId, schoolId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found"));
        return mapToResponse(exam);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ExamResponse> listExams(UUID schoolId, ExamStatus status, String academicYear, Pageable pageable) {
        Page<Exam> exams = examRepository.searchExams(schoolId, status, academicYear, pageable);
        return exams.map(this::mapToResponse);
    }
    
    @Override
    public void deleteExam(UUID examId, UUID schoolId) {
        Exam exam = examRepository.findByExamIdAndSchoolId(examId, schoolId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found"));
        
        exam.setStatus(ExamStatus.DELETED);
        examRepository.save(exam);
    }
    
    @Override
    public List<ExamTimetableResponse> createTimetable(UUID examId, List<ExamTimetableRequest> requests, UUID schoolId) {
        // Verify exam exists and belongs to school
        Exam exam = examRepository.findByExamIdAndSchoolId(examId, schoolId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found"));
        
        List<ExamTimetable> timetables = requests.stream().map(request -> {
            // Check for duplicates
            if (timetableRepository.existsByExamIdAndClassIdAndSectionIdAndSubjectId(
                    examId, request.getClassId(), request.getSectionId(), request.getSubjectId())) {
                throw new InvalidMarksException("Timetable entry already exists for this subject");
            }
            
            // Validate times
            if (request.getStartTime().isAfter(request.getEndTime())) {
                throw new InvalidMarksException("Start time cannot be after end time");
            }
            
            return ExamTimetable.builder()
                    .examId(examId)
                    .classId(request.getClassId())
                    .sectionId(request.getSectionId())
                    .subjectId(request.getSubjectId())
                    .examDate(request.getExamDate())
                    .startTime(request.getStartTime())
                    .endTime(request.getEndTime())
                    .build();
        }).collect(Collectors.toList());
        
        timetables = timetableRepository.saveAll(timetables);
        return timetables.stream().map(this::mapToTimetableResponse).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ExamTimetableResponse> getTimetable(UUID examId, UUID classId, UUID sectionId) {
        List<ExamTimetable> timetables = timetableRepository.findTimetableByExamAndClass(examId, classId, sectionId);
        return timetables.stream().map(this::mapToTimetableResponse).collect(Collectors.toList());
    }
    
    private ExamResponse mapToResponse(Exam exam) {
        return ExamResponse.builder()
                .examId(exam.getExamId())
                .schoolId(exam.getSchoolId())
                .examName(exam.getExamName())
                .description(exam.getDescription())
                .startDate(exam.getStartDate())
                .endDate(exam.getEndDate())
                .academicYear(exam.getAcademicYear())
                .status(exam.getStatus())
                .createdAt(exam.getCreatedAt())
                .updatedAt(exam.getUpdatedAt())
                .build();
    }
    
    private ExamTimetableResponse mapToTimetableResponse(ExamTimetable timetable) {
        return ExamTimetableResponse.builder()
                .timetableId(timetable.getTimetableId())
                .examId(timetable.getExamId())
                .classId(timetable.getClassId())
                .sectionId(timetable.getSectionId())
                .subjectId(timetable.getSubjectId())
                .examDate(timetable.getExamDate())
                .startTime(timetable.getStartTime())
                .endTime(timetable.getEndTime())
                .createdAt(timetable.getCreatedAt())
                .updatedAt(timetable.getUpdatedAt())
                .build();
    }
}

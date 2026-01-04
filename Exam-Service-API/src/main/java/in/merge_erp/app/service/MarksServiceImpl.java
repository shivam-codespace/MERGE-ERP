package in.merge_erp.app.service;

import in.merge_erp.app.dto.request.MarksCreateRequest;
import in.merge_erp.app.dto.request.MarksUpdateRequest;
import in.merge_erp.app.dto.response.MarksResponse;
import in.merge_erp.app.entity.Marks;
import in.merge_erp.app.enums.Grade;
import in.merge_erp.app.exception.DuplicateMarksException;
import in.merge_erp.app.exception.ExamNotFoundException;
import in.merge_erp.app.exception.InvalidMarksException;
import in.merge_erp.app.repository.MarksRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@Transactional
public class MarksServiceImpl implements MarksService {
    
    private final MarksRepository marksRepository;
    
    public MarksServiceImpl(MarksRepository marksRepository) {
        this.marksRepository = marksRepository;
    }
    
    @Override
    public MarksResponse addMarks(MarksCreateRequest request, UUID teacherId) {
        // Validate marks
        if (request.getMarksObtained().compareTo(request.getMaximumMarks()) > 0) {
            throw new InvalidMarksException("Marks obtained cannot be greater than maximum marks");
        }
        
        // Check for duplicate
        if (marksRepository.existsByStudentIdAndExamIdAndSubjectId(
                request.getStudentId(), request.getExamId(), request.getSubjectId())) {
            throw new DuplicateMarksException("Marks already exist for this student, exam, and subject");
        }
        
        Marks marks = Marks.builder()
                .studentId(request.getStudentId())
                .examId(request.getExamId())
                .subjectId(request.getSubjectId())
                .classId(request.getClassId())
                .sectionId(request.getSectionId())
                .teacherId(teacherId)
                .marksObtained(request.getMarksObtained())
                .maximumMarks(request.getMaximumMarks())
                .remarks(request.getRemarks())
                .build();
        
        // Calculate percentage and grade
        calculateGrade(marks);
        
        marks = marksRepository.save(marks);
        return mapToResponse(marks);
    }
    
    @Override
    public MarksResponse updateMarks(UUID markId, MarksUpdateRequest request, UUID teacherId) {
        Marks marks = marksRepository.findById(markId)
                .orElseThrow(() -> new ExamNotFoundException("Marks not found"));
        
        // Validate teacher owns these marks
        if (!marks.getTeacherId().equals(teacherId)) {
            throw new InvalidMarksException("You can only update marks you entered");
        }
        
        // Validate marks
        if (request.getMarksObtained().compareTo(request.getMaximumMarks()) > 0) {
            throw new InvalidMarksException("Marks obtained cannot be greater than maximum marks");
        }
        
        marks.setMarksObtained(request.getMarksObtained());
        marks.setMaximumMarks(request.getMaximumMarks());
        marks.setRemarks(request.getRemarks());
        
        // Recalculate percentage and grade
        calculateGrade(marks);
        
        marks = marksRepository.save(marks);
        return mapToResponse(marks);
    }
    
    @Override
    @Transactional(readOnly = true)
    public MarksResponse getMarksById(UUID markId) {
        Marks marks = marksRepository.findById(markId)
                .orElseThrow(() -> new ExamNotFoundException("Marks not found"));
        return mapToResponse(marks);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MarksResponse> getMarksByTeacher(UUID teacherId, Pageable pageable) {
        Page<Marks> marks = marksRepository.findByTeacherId(teacherId, pageable);
        return marks.map(this::mapToResponse);
    }
    
    @Override
    public void deleteMarks(UUID markId, UUID teacherId) {
        Marks marks = marksRepository.findById(markId)
                .orElseThrow(() -> new ExamNotFoundException("Marks not found"));
        
        // Validate teacher owns these marks
        if (!marks.getTeacherId().equals(teacherId)) {
            throw new InvalidMarksException("You can only delete marks you entered");
        }
        
        marksRepository.delete(marks);
    }
    
    private void calculateGrade(Marks marks) {
        BigDecimal percentage = marks.getMarksObtained()
                .divide(marks.getMaximumMarks(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
        
        marks.setPercentage(percentage);
        marks.setGrade(Grade.fromPercentage(percentage).getDisplayName());
    }
    
    private MarksResponse mapToResponse(Marks marks) {
        return MarksResponse.builder()
                .markId(marks.getMarkId())
                .studentId(marks.getStudentId())
                .examId(marks.getExamId())
                .subjectId(marks.getSubjectId())
                .classId(marks.getClassId())
                .sectionId(marks.getSectionId())
                .teacherId(marks.getTeacherId())
                .marksObtained(marks.getMarksObtained())
                .maximumMarks(marks.getMaximumMarks())
                .percentage(marks.getPercentage())
                .grade(marks.getGrade())
                .remarks(marks.getRemarks())
                .createdAt(marks.getCreatedAt())
                .updatedAt(marks.getUpdatedAt())
                .build();
    }
}

package in.merge_erp.app.service;

import in.merge_erp.app.dto.response.ClassResultSummaryResponse;
import in.merge_erp.app.dto.response.StudentResultResponse;
import in.merge_erp.app.entity.Exam;
import in.merge_erp.app.entity.Marks;
import in.merge_erp.app.enums.Grade;
import in.merge_erp.app.exception.ExamNotFoundException;
import in.merge_erp.app.exception.UnauthorizedAccessException;
import in.merge_erp.app.repository.ExamRepository;
import in.merge_erp.app.repository.MarksRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ResultServiceImpl implements ResultService {
    
    private final MarksRepository marksRepository;
    private final ExamRepository examRepository;
    
    public ResultServiceImpl(MarksRepository marksRepository, ExamRepository examRepository) {
        this.marksRepository = marksRepository;
        this.examRepository = examRepository;
    }
    
    @Override
    public StudentResultResponse getStudentResult(UUID studentId, UUID examId, String role, UUID userId) {
        // Authorization check
        if ("ROLE_STUDENT".equals(role) && !userId.equals(studentId)) {
            throw new UnauthorizedAccessException("Students can only view their own results");
        }
        
        // Get exam details
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found"));
        
        // Get marks
        List<Marks> marksList = marksRepository.findByStudentIdAndExamId(studentId, examId);
        
        if (marksList.isEmpty()) {
            throw new ExamNotFoundException("No marks found for this student in this exam");
        }
        
        // Calculate overall percentage
        BigDecimal totalObtained = marksList.stream()
                .map(Marks::getMarksObtained)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalMaximum = marksList.stream()
                .map(Marks::getMaximumMarks)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal overallPercentage = totalObtained
                .divide(totalMaximum, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
        
        String overallGrade = Grade.fromPercentage(overallPercentage).getDisplayName();
        
        // Calculate rank
        Marks firstMark = marksList.get(0);
        int rank = calculateRank(studentId, examId, firstMark.getClassId(), firstMark.getSectionId(), overallPercentage);
        
        // Get total students
        Integer totalStudents = marksRepository.countStudentsByExam(examId, firstMark.getClassId(), firstMark.getSectionId());
        
        // Map subjects
        List<StudentResultResponse.SubjectResult> subjects = marksList.stream()
                .map(marks -> StudentResultResponse.SubjectResult.builder()
                        .subjectId(marks.getSubjectId())
                        .subjectName("Subject-" + marks.getSubjectId()) // TODO: Fetch from Subject Service
                        .marksObtained(marks.getMarksObtained().toString())
                        .maximumMarks(marks.getMaximumMarks().toString())
                        .percentage(marks.getPercentage().toString() + "%")
                        .grade(marks.getGrade())
                        .remarks(marks.getRemarks())
                        .build())
                .collect(Collectors.toList());
        
        return StudentResultResponse.builder()
                .studentId(studentId)
                .examId(examId)
                .examName(exam.getExamName())
                .overallPercentage(overallPercentage.toString() + "%")
                .grade(overallGrade)
                .rank(rank)
                .totalStudents(totalStudents)
                .subjects(subjects)
                .build();
    }
    
    @Override
    public ClassResultSummaryResponse getClassResult(UUID classId, UUID sectionId, UUID examId, String role, UUID userSchoolId) {
        // Get exam details
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found"));
        
        // Get all marks for class
        List<Marks> allMarks = marksRepository.findByExamIdAndClassIdAndSectionId(examId, classId, sectionId);
        
        if (allMarks.isEmpty()) {
            throw new ExamNotFoundException("No marks found for this class in this exam");
        }
        
        // Calculate class average
        BigDecimal classAverage = marksRepository.calculateClassAverage(examId, classId, sectionId);
        
        // Calculate student-wise percentages
        Map<UUID, BigDecimal> studentPercentages = new HashMap<>();
        Map<UUID, List<Marks>> studentMarksMap = allMarks.stream()
                .collect(Collectors.groupingBy(Marks::getStudentId));
        
        for (Map.Entry<UUID, List<Marks>> entry : studentMarksMap.entrySet()) {
            UUID studentId = entry.getKey();
            List<Marks> studentMarks = entry.getValue();
            
            BigDecimal totalObtained = studentMarks.stream()
                    .map(Marks::getMarksObtained)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalMaximum = studentMarks.stream()
                    .map(Marks::getMaximumMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal percentage = totalObtained
                    .divide(totalMaximum, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
            
            studentPercentages.put(studentId, percentage);
        }
        
        // Find highest and lowest
        BigDecimal highestPercentage = studentPercentages.values().stream()
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal lowestPercentage = studentPercentages.values().stream()
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        // Get top 3 students
        List<ClassResultSummaryResponse.TopperInfo> toppers = studentPercentages.entrySet().stream()
                .sorted(Map.Entry.<UUID, BigDecimal>comparingByValue().reversed())
                .limit(3)
                .map(entry -> {
                    int rank = calculateRank(entry.getKey(), examId, classId, sectionId, entry.getValue());
                    return ClassResultSummaryResponse.TopperInfo.builder()
                            .studentId(entry.getKey())
                            .studentName("Student-" + entry.getKey()) // TODO: Fetch from Student Service
                            .percentage(entry.getValue())
                            .grade(Grade.fromPercentage(entry.getValue()).getDisplayName())
                            .rank(rank)
                            .build();
                })
                .collect(Collectors.toList());
        
        return ClassResultSummaryResponse.builder()
                .examId(examId)
                .examName(exam.getExamName())
                .classId(classId)
                .sectionId(sectionId)
                .totalStudents(studentPercentages.size())
                .classAverage(classAverage)
                .highestPercentage(highestPercentage)
                .lowestPercentage(lowestPercentage)
                .toppers(toppers)
                .build();
    }
    
    private int calculateRank(UUID studentId, UUID examId, UUID classId, UUID sectionId, BigDecimal percentage) {
        List<Marks> allMarks = marksRepository.findByExamIdAndClassIdAndSectionId(examId, classId, sectionId);
        
        Map<UUID, BigDecimal> studentPercentages = new HashMap<>();
        Map<UUID, List<Marks>> studentMarksMap = allMarks.stream()
                .collect(Collectors.groupingBy(Marks::getStudentId));
        
        for (Map.Entry<UUID, List<Marks>> entry : studentMarksMap.entrySet()) {
            List<Marks> studentMarks = entry.getValue();
            
            BigDecimal totalObtained = studentMarks.stream()
                    .map(Marks::getMarksObtained)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalMaximum = studentMarks.stream()
                    .map(Marks::getMaximumMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal studentPercentage = totalObtained
                    .divide(totalMaximum, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            
            studentPercentages.put(entry.getKey(), studentPercentage);
        }
        
        List<BigDecimal> sortedPercentages = studentPercentages.values().stream()
                .sorted(Comparator.reverseOrder())
                .distinct()
                .collect(Collectors.toList());
        
        return sortedPercentages.indexOf(percentage) + 1;
    }
}

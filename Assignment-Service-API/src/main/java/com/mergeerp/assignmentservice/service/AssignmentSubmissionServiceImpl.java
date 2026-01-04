package com.mergeerp.assignmentservice.service;

import com.mergeerp.assignmentservice.dto.request.GradeSubmissionRequest;
import com.mergeerp.assignmentservice.dto.request.SubmitAssignmentRequest;
import com.mergeerp.assignmentservice.dto.response.AssignmentSubmissionResponse;
import com.mergeerp.assignmentservice.entity.Assignment;
import com.mergeerp.assignmentservice.entity.AssignmentSubmission;
import com.mergeerp.assignmentservice.enums.SubmissionStatus;
import com.mergeerp.assignmentservice.exception.AssignmentNotFoundException;
import com.mergeerp.assignmentservice.exception.SubmissionNotFoundException;
import com.mergeerp.assignmentservice.exception.UnauthorizedAccessException;
import com.mergeerp.assignmentservice.repository.AssignmentRepository;
import com.mergeerp.assignmentservice.repository.AssignmentSubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AssignmentSubmissionServiceImpl implements AssignmentSubmissionService {
    
    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final FileStorageService fileStorageService;
    private final ModelMapper modelMapper;
    
    @Override
    public AssignmentSubmissionResponse submitAssignment(UUID assignmentId, SubmitAssignmentRequest request, UUID studentId) {
        log.info("Student {} submitting assignment: {}", studentId, assignmentId);
        
        // Verify assignment exists
        Assignment assignment = assignmentRepository.findById(assignmentId)
            .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found with ID: " + assignmentId));
        
        // Check if student already submitted
        submissionRepository.findByAssignmentIdAndStudentId(assignmentId, studentId)
            .ifPresent(existing -> {
                throw new IllegalStateException("You have already submitted this assignment. Use update instead.");
            });
        
        AssignmentSubmission submission = new AssignmentSubmission();
        submission.setAssignmentId(assignmentId);
        submission.setStudentId(studentId);
        submission.setSubmissionText(request.getSubmissionText());
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.SUBMITTED);
        
        // Handle file upload
        if (request.getFile() != null && !request.getFile().isEmpty()) {
            String fileUrl = fileStorageService.storeFile(request.getFile(), "submissions");
            submission.setFileUrl(fileUrl);
        }
        
        AssignmentSubmission savedSubmission = submissionRepository.save(submission);
        log.info("Assignment submitted successfully with ID: {}", savedSubmission.getId());
        
        return mapToResponse(savedSubmission);
    }
    
    @Override
    public AssignmentSubmissionResponse updateSubmission(UUID id, SubmitAssignmentRequest request, UUID studentId) {
        log.info("Student {} updating submission: {}", studentId, id);
        
        AssignmentSubmission submission = submissionRepository.findById(id)
            .orElseThrow(() -> new SubmissionNotFoundException("Submission not found with ID: " + id));
        
        // Check if student owns this submission
        if (!submission.getStudentId().equals(studentId)) {
            throw new UnauthorizedAccessException("You are not authorized to update this submission");
        }
        
        // Check if already graded
        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new IllegalStateException("Cannot update a graded submission");
        }
        
        submission.setSubmissionText(request.getSubmissionText());
        submission.setSubmittedAt(LocalDateTime.now());
        
        // Handle file upload
        if (request.getFile() != null && !request.getFile().isEmpty()) {
            // Delete old file if exists
            if (submission.getFileUrl() != null) {
                try {
                    fileStorageService.deleteFile(submission.getFileUrl());
                } catch (Exception e) {
                    log.warn("Failed to delete old submission file: {}", e.getMessage());
                }
            }
            String fileUrl = fileStorageService.storeFile(request.getFile(), "submissions");
            submission.setFileUrl(fileUrl);
        }
        
        AssignmentSubmission updatedSubmission = submissionRepository.save(submission);
        log.info("Submission updated successfully: {}", id);
        
        return mapToResponse(updatedSubmission);
    }

    
    @Override
    public AssignmentSubmissionResponse gradeSubmission(UUID id, GradeSubmissionRequest request, UUID teacherId) {
        log.info("Teacher {} grading submission: {}", teacherId, id);
        
        AssignmentSubmission submission = submissionRepository.findById(id)
            .orElseThrow(() -> new SubmissionNotFoundException("Submission not found with ID: " + id));
        
        // Verify teacher owns the assignment
        Assignment assignment = assignmentRepository.findById(submission.getAssignmentId())
            .orElseThrow(() -> new AssignmentNotFoundException("Assignment not found"));
        
        if (!assignment.getCreatedByTeacherId().equals(teacherId)) {
            throw new UnauthorizedAccessException("You are not authorized to grade this submission");
        }
        
        submission.setGrade(request.getGrade());
        submission.setRemarks(request.getRemarks());
        submission.setGradedAt(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.GRADED);
        
        AssignmentSubmission gradedSubmission = submissionRepository.save(submission);
        log.info("Submission graded successfully: {}", id);
        
        return mapToResponse(gradedSubmission);
    }
    
    @Override
    @Transactional(readOnly = true)
    public AssignmentSubmissionResponse getSubmissionById(UUID id) {
        log.info("Fetching submission: {}", id);
        
        AssignmentSubmission submission = submissionRepository.findById(id)
            .orElseThrow(() -> new SubmissionNotFoundException("Submission not found with ID: " + id));
        
        return mapToResponse(submission);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AssignmentSubmissionResponse> listSubmissionsByAssignment(UUID assignmentId, Pageable pageable) {
        log.info("Listing submissions for assignment: {}", assignmentId);
        
        Page<AssignmentSubmission> submissions = submissionRepository.findByAssignmentId(assignmentId, pageable);
        return submissions.map(this::mapToResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<AssignmentSubmissionResponse> listSubmissionsByStudent(UUID studentId, Pageable pageable) {
        log.info("Listing submissions for student: {}", studentId);
        
        Page<AssignmentSubmission> submissions = submissionRepository.findByStudentId(studentId, pageable);
        return submissions.map(this::mapToResponse);
    }
    
    private AssignmentSubmissionResponse mapToResponse(AssignmentSubmission submission) {
        AssignmentSubmissionResponse response = modelMapper.map(submission, AssignmentSubmissionResponse.class);
        response.setStatus(submission.getStatus().name());
        return response;
    }
}

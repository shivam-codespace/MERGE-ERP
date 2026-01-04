package com.mergeerp.assignmentservice.service;

import com.mergeerp.assignmentservice.dto.request.GradeSubmissionRequest;
import com.mergeerp.assignmentservice.dto.request.SubmitAssignmentRequest;
import com.mergeerp.assignmentservice.dto.response.AssignmentSubmissionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AssignmentSubmissionService {
    
    AssignmentSubmissionResponse submitAssignment(UUID assignmentId, SubmitAssignmentRequest request, UUID studentId);
    
    AssignmentSubmissionResponse updateSubmission(UUID id, SubmitAssignmentRequest request, UUID studentId);
    
    AssignmentSubmissionResponse gradeSubmission(UUID id, GradeSubmissionRequest request, UUID teacherId);
    
    AssignmentSubmissionResponse getSubmissionById(UUID id);
    
    Page<AssignmentSubmissionResponse> listSubmissionsByAssignment(UUID assignmentId, Pageable pageable);
    
    Page<AssignmentSubmissionResponse> listSubmissionsByStudent(UUID studentId, Pageable pageable);
}

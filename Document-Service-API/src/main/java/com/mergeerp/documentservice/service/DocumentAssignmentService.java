package com.mergeerp.documentservice.service;

import com.mergeerp.documentservice.dto.request.DocumentAssignmentRequest;
import com.mergeerp.documentservice.dto.response.DocumentAssignmentResponse;

import java.util.List;
import java.util.UUID;

public interface DocumentAssignmentService {
    
    DocumentAssignmentResponse assignDocument(DocumentAssignmentRequest request, UUID userId);
    
    List<DocumentAssignmentResponse> listAssignedToStudent(UUID studentId);
    
    List<DocumentAssignmentResponse> listAssignedToClass(UUID classId);
}

package com.mergeerp.documentservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mergeerp.documentservice.dto.request.DocumentAssignmentRequest;
import com.mergeerp.documentservice.dto.response.DocumentAssignmentResponse;
import com.mergeerp.documentservice.entity.DocumentAssignment;
import com.mergeerp.documentservice.enums.DocumentStatus;
import com.mergeerp.documentservice.repository.DocumentAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentAssignmentServiceImpl implements DocumentAssignmentService {
    
    private final DocumentAssignmentRepository assignmentRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public DocumentAssignmentResponse assignDocument(DocumentAssignmentRequest request, UUID userId) {
        log.info("Assigning document: {} to role: {}", request.getDocumentId(), request.getTargetRole());
        
        String studentIdsJson = null;
        if (request.getTargetStudentIds() != null && !request.getTargetStudentIds().isEmpty()) {
            try {
                studentIdsJson = objectMapper.writeValueAsString(request.getTargetStudentIds());
            } catch (JsonProcessingException e) {
                log.error("Error converting student IDs to JSON", e);
            }
        }
        
        DocumentAssignment assignment = DocumentAssignment.builder()
                .documentId(request.getDocumentId())
                .targetRole(request.getTargetRole())
                .targetClassId(request.getTargetClassId())
                .targetStudentIds(studentIdsJson)
                .assignedAt(LocalDateTime.now())
                .status(DocumentStatus.ACTIVE)
                .build();
        
        DocumentAssignment saved = assignmentRepository.save(assignment);
        log.info("Document assigned successfully with ID: {}", saved.getId());
        
        return mapToResponse(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DocumentAssignmentResponse> listAssignedToStudent(UUID studentId) {
        log.info("Listing documents assigned to student: {}", studentId);
        
        List<DocumentAssignment> assignments = assignmentRepository.findAssignedToStudent(studentId.toString());
        return assignments.stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<DocumentAssignmentResponse> listAssignedToClass(UUID classId) {
        log.info("Listing documents assigned to class: {}", classId);
        
        List<DocumentAssignment> assignments = assignmentRepository.findByTargetClassId(classId, org.springframework.data.domain.Pageable.unpaged()).getContent();
        return assignments.stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    
    private DocumentAssignmentResponse mapToResponse(DocumentAssignment assignment) {
        List<UUID> studentIds = null;
        if (assignment.getTargetStudentIds() != null) {
            try {
                studentIds = objectMapper.readValue(assignment.getTargetStudentIds(), 
                        objectMapper.getTypeFactory().constructCollectionType(List.class, UUID.class));
            } catch (JsonProcessingException e) {
                log.error("Error parsing student IDs from JSON", e);
            }
        }
        
        return DocumentAssignmentResponse.builder()
                .id(assignment.getId())
                .documentId(assignment.getDocumentId())
                .targetRole(assignment.getTargetRole().name())
                .targetClassId(assignment.getTargetClassId())
                .targetStudentIds(studentIds)
                .assignedAt(assignment.getAssignedAt())
                .status(assignment.getStatus().name())
                .build();
    }
}

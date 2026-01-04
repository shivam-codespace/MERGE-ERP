package com.mergeerp.utilsservice.service.impl;

import com.mergeerp.utilsservice.client.*;
import com.mergeerp.utilsservice.dto.request.*;
import com.mergeerp.utilsservice.dto.response.DocumentResponse;
import com.mergeerp.utilsservice.entity.GeneratedDocument;
import com.mergeerp.utilsservice.exception.DocumentGenerationException;
import com.mergeerp.utilsservice.exception.ResourceNotFoundException;
import com.mergeerp.utilsservice.repository.GeneratedDocumentRepository;
import com.mergeerp.utilsservice.service.DocumentGenerationService;
import com.mergeerp.utilsservice.util.ExcelGenerator;
import com.mergeerp.utilsservice.util.PDFGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentGenerationServiceImpl implements DocumentGenerationService {
    
    private final GeneratedDocumentRepository documentRepository;
    private final StudentServiceClient studentServiceClient;
    private final ExamServiceClient examServiceClient;
    private final FeeServiceClient feeServiceClient;
    private final AttendanceServiceClient attendanceServiceClient;
    private final SchoolServiceClient schoolServiceClient;
    private final PDFGenerator pdfGenerator;
    private final ExcelGenerator excelGenerator;
    
    @Value("${document.storage.path:./documents}")
    private String documentStoragePath;
    
    @Override
    @Transactional
    public DocumentResponse generateAdmitCard(ExamCardRequest request, UUID userId) {
        log.info("Generating admit card for exam: {}", request.getExamId());
        
        try {
            // Fetch exam details
            Map<String, Object> examData = examServiceClient.getExamById(request.getExamId());
            Map<String, Object> schoolData = schoolServiceClient.getSchoolById(request.getSchoolId());
            
            if (request.getStudentId() != null) {
                // Single student
                return generateSingleAdmitCard(request, examData, schoolData, userId);
            } else if (request.getStudentIds() != null && !request.getStudentIds().isEmpty()) {
                // Bulk generation
                return generateBulkAdmitCards(request, examData, schoolData, userId);
            } else {
                throw new IllegalArgumentException("Either studentId or studentIds must be provided");
            }
            
        } catch (Exception e) {
            log.error("Error generating admit card", e);
            throw new DocumentGenerationException("Failed to generate admit card", e);
        }
    }
    
    private DocumentResponse generateSingleAdmitCard(
            ExamCardRequest request, Map<String, Object> examData, 
            Map<String, Object> schoolData, UUID userId) throws IOException {
        
        Map<String, Object> studentData = studentServiceClient.getStudentById(request.getStudentId());
        
        Map<String, Object> pdfData = new HashMap<>();
        pdfData.put("schoolName", schoolData.get("name"));
        pdfData.put("studentName", studentData.get("firstName") + " " + studentData.get("lastName"));
        pdfData.put("rollNumber", studentData.get("rollNumber"));
        pdfData.put("className", studentData.get("className"));
        pdfData.put("examName", examData.get("name"));
        pdfData.put("examDate", examData.get("startDate"));
        
        if (request.getIncludeQRCode()) {
            pdfData.put("qrData", "EXAM:" + request.getExamId() + ":STUDENT:" + request.getStudentId());
        }
        
        byte[] pdfBytes = pdfGenerator.generateAdmitCard(pdfData);
        
        // Save to file system
        String fileName = "admit_card_" + request.getStudentId() + "_" + System.currentTimeMillis() + ".pdf";
        Path filePath = saveDocument(fileName, pdfBytes);
        
        // Save metadata to database
        GeneratedDocument document = GeneratedDocument.builder()
            .schoolId(request.getSchoolId())
            .documentType("ADMIT_CARD")
            .fileName(fileName)
            .filePath(filePath.toString())
            .fileFormat("PDF")
            .studentId(request.getStudentId())
            .examId(request.getExamId())
            .generatedBy(userId)
            .fileSize((long) pdfBytes.length)
            .status("GENERATED")
            .expiresAt(LocalDateTime.now().plusDays(30))
            .build();
        
        document = documentRepository.save(document);
        
        return DocumentResponse.builder()
            .documentId(document.getId())
            .documentType("ADMIT_CARD")
            .fileName(fileName)
            .downloadUrl("/api/v1/utils/documents/" + document.getId() + "/download")
            .fileFormat("PDF")
            .fileSize((long) pdfBytes.length)
            .generatedAt(document.getCreatedAt())
            .expiresAt(document.getExpiresAt())
            .build();
    }
    
    private DocumentResponse generateBulkAdmitCards(
            ExamCardRequest request, Map<String, Object> examData,
            Map<String, Object> schoolData, UUID userId) {
        
        List<DocumentResponse> bulkDocuments = new ArrayList<>();
        
        for (UUID studentId : request.getStudentIds()) {
            try {
                ExamCardRequest singleRequest = new ExamCardRequest();
                singleRequest.setSchoolId(request.getSchoolId());
                singleRequest.setExamId(request.getExamId());
                singleRequest.setStudentId(studentId);
                singleRequest.setIncludeQRCode(request.getIncludeQRCode());
                singleRequest.setIncludeBarcode(request.getIncludeBarcode());
                
                DocumentResponse doc = generateSingleAdmitCard(singleRequest, examData, schoolData, userId);
                bulkDocuments.add(doc);
            } catch (Exception e) {
                log.error("Error generating admit card for student: {}", studentId, e);
            }
        }
        
        return DocumentResponse.builder()
            .documentType("ADMIT_CARD_BULK")
            .bulkDocuments(bulkDocuments)
            .build();
    }
    
    @Override
    @Transactional
    public DocumentResponse generateFeeSlip(FeeSlipRequest request, UUID userId) {
        log.info("Generating fee slip for student: {}", request.getStudentId());
        
        try {
            Map<String, Object> studentData = studentServiceClient.getStudentById(request.getStudentId());
            Map<String, Object> feeData = feeServiceClient.getStudentFees(request.getStudentId());
            Map<String, Object> schoolData = schoolServiceClient.getSchoolById(request.getSchoolId());
            
            Map<String, Object> pdfData = new HashMap<>();
            pdfData.put("schoolName", schoolData.get("name"));
            pdfData.put("studentName", studentData.get("firstName") + " " + studentData.get("lastName"));
            pdfData.put("rollNumber", studentData.get("rollNumber"));
            pdfData.put("className", studentData.get("className"));
            pdfData.putAll(feeData);
            
            byte[] pdfBytes = pdfGenerator.generateFeeSlip(pdfData);
            
            String fileName = "fee_slip_" + request.getStudentId() + "_" + System.currentTimeMillis() + ".pdf";
            Path filePath = saveDocument(fileName, pdfBytes);
            
            GeneratedDocument document = GeneratedDocument.builder()
                .schoolId(request.getSchoolId())
                .documentType("FEE_SLIP")
                .fileName(fileName)
                .filePath(filePath.toString())
                .fileFormat("PDF")
                .studentId(request.getStudentId())
                .generatedBy(userId)
                .fileSize((long) pdfBytes.length)
                .status("GENERATED")
                .expiresAt(LocalDateTime.now().plusDays(90))
                .build();
            
            document = documentRepository.save(document);
            
            return DocumentResponse.builder()
                .documentId(document.getId())
                .documentType("FEE_SLIP")
                .fileName(fileName)
                .downloadUrl("/api/v1/utils/documents/" + document.getId() + "/download")
                .fileFormat("PDF")
                .fileSize((long) pdfBytes.length)
                .generatedAt(document.getCreatedAt())
                .expiresAt(document.getExpiresAt())
                .build();
                
        } catch (Exception e) {
            log.error("Error generating fee slip", e);
            throw new DocumentGenerationException("Failed to generate fee slip", e);
        }
    }
    
    @Override
    @Transactional
    public DocumentResponse generateIdCard(IdCardRequest request, UUID userId) {
        log.info("Generating ID card for student: {}", request.getStudentId());
        
        try {
            Map<String, Object> studentData = studentServiceClient.getStudentById(request.getStudentId());
            Map<String, Object> schoolData = schoolServiceClient.getSchoolById(request.getSchoolId());
            
            Map<String, Object> pdfData = new HashMap<>();
            pdfData.put("schoolName", schoolData.get("name"));
            pdfData.put("studentName", studentData.get("firstName") + " " + studentData.get("lastName"));
            pdfData.put("rollNumber", studentData.get("rollNumber"));
            pdfData.put("className", studentData.get("className"));
            pdfData.put("dateOfBirth", studentData.get("dateOfBirth"));
            
            if (request.getIncludeQRCode()) {
                pdfData.put("qrData", "STUDENT:" + request.getStudentId());
            }
            
            byte[] pdfBytes = pdfGenerator.generateIdCard(pdfData);
            
            String fileName = "id_card_" + request.getStudentId() + "_" + System.currentTimeMillis() + ".pdf";
            Path filePath = saveDocument(fileName, pdfBytes);
            
            GeneratedDocument document = GeneratedDocument.builder()
                .schoolId(request.getSchoolId())
                .documentType("ID_CARD")
                .fileName(fileName)
                .filePath(filePath.toString())
                .fileFormat("PDF")
                .studentId(request.getStudentId())
                .generatedBy(userId)
                .fileSize((long) pdfBytes.length)
                .status("GENERATED")
                .build();
            
            document = documentRepository.save(document);
            
            return DocumentResponse.builder()
                .documentId(document.getId())
                .documentType("ID_CARD")
                .fileName(fileName)
                .downloadUrl("/api/v1/utils/documents/" + document.getId() + "/download")
                .fileFormat("PDF")
                .fileSize((long) pdfBytes.length)
                .generatedAt(document.getCreatedAt())
                .build();
                
        } catch (Exception e) {
            log.error("Error generating ID card", e);
            throw new DocumentGenerationException("Failed to generate ID card", e);
        }
    }
    
    @Override
    @Transactional
    public DocumentResponse generateReportCard(ResultGenerationRequest request, UUID userId) {
        log.info("Generating report card for exam: {}, student: {}", request.getExamId(), request.getStudentId());
        
        try {
            Map<String, Object> studentData = studentServiceClient.getStudentById(request.getStudentId());
            Map<String, Object> examData = examServiceClient.getExamById(request.getExamId());
            Map<String, Object> resultData = examServiceClient.getStudentResult(request.getExamId(), request.getStudentId());
            Map<String, Object> schoolData = schoolServiceClient.getSchoolById(request.getSchoolId());
            
            Map<String, Object> pdfData = new HashMap<>();
            pdfData.put("schoolName", schoolData.get("name"));
            pdfData.put("studentName", studentData.get("firstName") + " " + studentData.get("lastName"));
            pdfData.put("rollNumber", studentData.get("rollNumber"));
            pdfData.put("className", studentData.get("className"));
            pdfData.put("examName", examData.get("name"));
            pdfData.putAll(resultData);
            
            byte[] pdfBytes = pdfGenerator.generateReportCard(pdfData);
            
            String fileName = "report_card_" + request.getStudentId() + "_" + request.getExamId() + ".pdf";
            Path filePath = saveDocument(fileName, pdfBytes);
            
            GeneratedDocument document = GeneratedDocument.builder()
                .schoolId(request.getSchoolId())
                .documentType("REPORT_CARD")
                .fileName(fileName)
                .filePath(filePath.toString())
                .fileFormat("PDF")
                .studentId(request.getStudentId())
                .examId(request.getExamId())
                .generatedBy(userId)
                .fileSize((long) pdfBytes.length)
                .status("GENERATED")
                .build();
            
            document = documentRepository.save(document);
            
            return DocumentResponse.builder()
                .documentId(document.getId())
                .documentType("REPORT_CARD")
                .fileName(fileName)
                .downloadUrl("/api/v1/utils/documents/" + document.getId() + "/download")
                .fileFormat("PDF")
                .fileSize((long) pdfBytes.length)
                .generatedAt(document.getCreatedAt())
                .build();
                
        } catch (Exception e) {
            log.error("Error generating report card", e);
            throw new DocumentGenerationException("Failed to generate report card", e);
        }
    }
    
    @Override
    @Transactional
    public DocumentResponse exportAttendance(AttendanceExportRequest request, UUID userId) {
        log.info("Exporting attendance for student: {}", request.getStudentId());
        
        try {
            Map<String, Object> attendanceData = attendanceServiceClient.getStudentAttendance(
                request.getStudentId(), request.getStartDate(), request.getEndDate()
            );
            
            byte[] fileBytes;
            String fileFormat = request.getFormat().toUpperCase();
            
            if ("EXCEL".equals(fileFormat)) {
                fileBytes = excelGenerator.generateAttendanceExcel(attendanceData);
            } else {
                // PDF generation
                throw new UnsupportedOperationException("PDF format not yet implemented for attendance");
            }
            
            String fileName = "attendance_" + request.getStudentId() + "_" + System.currentTimeMillis() + 
                            "." + fileFormat.toLowerCase();
            Path filePath = saveDocument(fileName, fileBytes);
            
            GeneratedDocument document = GeneratedDocument.builder()
                .schoolId(request.getSchoolId())
                .documentType("ATTENDANCE_REPORT")
                .fileName(fileName)
                .filePath(filePath.toString())
                .fileFormat(fileFormat)
                .studentId(request.getStudentId())
                .generatedBy(userId)
                .fileSize((long) fileBytes.length)
                .status("GENERATED")
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();
            
            document = documentRepository.save(document);
            
            return DocumentResponse.builder()
                .documentId(document.getId())
                .documentType("ATTENDANCE_REPORT")
                .fileName(fileName)
                .downloadUrl("/api/v1/utils/documents/" + document.getId() + "/download")
                .fileFormat(fileFormat)
                .fileSize((long) fileBytes.length)
                .generatedAt(document.getCreatedAt())
                .expiresAt(document.getExpiresAt())
                .build();
                
        } catch (Exception e) {
            log.error("Error exporting attendance", e);
            throw new DocumentGenerationException("Failed to export attendance", e);
        }
    }
    
    @Override
    public byte[] downloadDocument(UUID documentId) {
        log.info("Downloading document: {}", documentId);
        
        GeneratedDocument document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        
        try {
            Path filePath = Paths.get(document.getFilePath());
            byte[] fileBytes = Files.readAllBytes(filePath);
            
            // Update status
            document.setStatus("DOWNLOADED");
            documentRepository.save(document);
            
            return fileBytes;
        } catch (IOException e) {
            log.error("Error reading document file", e);
            throw new DocumentGenerationException("Failed to read document file", e);
        }
    }
    
    private Path saveDocument(String fileName, byte[] data) throws IOException {
        Path directory = Paths.get(documentStoragePath);
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }
        
        Path filePath = directory.resolve(fileName);
        Files.write(filePath, data);
        
        log.info("Document saved: {}", filePath);
        return filePath;
    }
}

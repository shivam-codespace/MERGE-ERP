package com.mergeerp.utilsservice.util;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class PDFGenerator {
    
    private final QRCodeGenerator qrCodeGenerator;
    private final BarcodeGenerator barcodeGenerator;
    
    public byte[] generateAdmitCard(Map<String, Object> data) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            
            // Header
            Paragraph header = new Paragraph("ADMIT CARD")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);
            document.add(header);
            
            // School Info
            document.add(new Paragraph((String) data.get("schoolName"))
                .setFontSize(16)
                .setTextAlignment(TextAlignment.CENTER));
            
            // Student Info Table
            Table table = new Table(UnitValue.createPercentArray(new float[]{1, 2}));
            table.setWidth(UnitValue.createPercentValue(100));
            
            addTableRow(table, "Student Name:", (String) data.get("studentName"));
            addTableRow(table, "Roll Number:", (String) data.get("rollNumber"));
            addTableRow(table, "Class:", (String) data.get("className"));
            addTableRow(table, "Exam:", (String) data.get("examName"));
            addTableRow(table, "Exam Date:", (String) data.get("examDate"));
            
            document.add(table);
            
            // QR Code
            if (data.containsKey("qrData")) {
                byte[] qrCode = qrCodeGenerator.generateQRCode((String) data.get("qrData"));
                Image qrImage = new Image(ImageDataFactory.create(qrCode));
                qrImage.setWidth(100);
                document.add(qrImage);
            }
            
            document.close();
            log.info("Admit card PDF generated successfully");
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("Error generating admit card PDF", e);
            throw new RuntimeException("Failed to generate admit card", e);
        }
    }
    
    public byte[] generateFeeSlip(Map<String, Object> data) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            
            // Header
            document.add(new Paragraph("FEE RECEIPT")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER));
            
            document.add(new Paragraph((String) data.get("schoolName"))
                .setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER));
            
            // Student Info
            Table infoTable = new Table(2);
            infoTable.setWidth(UnitValue.createPercentValue(100));
            addTableRow(infoTable, "Student Name:", (String) data.get("studentName"));
            addTableRow(infoTable, "Roll Number:", (String) data.get("rollNumber"));
            addTableRow(infoTable, "Class:", (String) data.get("className"));
            document.add(infoTable);
            
            // Fee Details
            document.add(new Paragraph("Fee Details").setBold().setFontSize(14));
            Table feeTable = new Table(3);
            feeTable.setWidth(UnitValue.createPercentValue(100));
            feeTable.addHeaderCell("Description");
            feeTable.addHeaderCell("Amount");
            feeTable.addHeaderCell("Status");
            
            // Add fee items from data
            document.add(feeTable);
            
            document.close();
            log.info("Fee slip PDF generated successfully");
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("Error generating fee slip PDF", e);
            throw new RuntimeException("Failed to generate fee slip", e);
        }
    }
    
    public byte[] generateIdCard(Map<String, Object> data) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            
            // School Name
            document.add(new Paragraph((String) data.get("schoolName"))
                .setFontSize(16)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER));
            
            // Student Photo (if available)
            // Add photo logic here
            
            // Student Details
            Table table = new Table(2);
            table.setWidth(UnitValue.createPercentValue(100));
            addTableRow(table, "Name:", (String) data.get("studentName"));
            addTableRow(table, "Roll No:", (String) data.get("rollNumber"));
            addTableRow(table, "Class:", (String) data.get("className"));
            addTableRow(table, "DOB:", (String) data.get("dateOfBirth"));
            document.add(table);
            
            // QR Code
            if (data.containsKey("qrData")) {
                byte[] qrCode = qrCodeGenerator.generateQRCode((String) data.get("qrData"));
                Image qrImage = new Image(ImageDataFactory.create(qrCode));
                qrImage.setWidth(80);
                document.add(qrImage);
            }
            
            document.close();
            log.info("ID card PDF generated successfully");
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("Error generating ID card PDF", e);
            throw new RuntimeException("Failed to generate ID card", e);
        }
    }
    
    public byte[] generateReportCard(Map<String, Object> data) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            
            // Header
            document.add(new Paragraph("REPORT CARD")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER));
            
            document.add(new Paragraph((String) data.get("schoolName"))
                .setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER));
            
            // Student Info
            Table infoTable = new Table(2);
            infoTable.setWidth(UnitValue.createPercentValue(100));
            addTableRow(infoTable, "Student Name:", (String) data.get("studentName"));
            addTableRow(infoTable, "Roll Number:", (String) data.get("rollNumber"));
            addTableRow(infoTable, "Class:", (String) data.get("className"));
            addTableRow(infoTable, "Exam:", (String) data.get("examName"));
            document.add(infoTable);
            
            // Marks Table
            document.add(new Paragraph("Marks Obtained").setBold().setFontSize(14));
            Table marksTable = new Table(4);
            marksTable.setWidth(UnitValue.createPercentValue(100));
            marksTable.addHeaderCell("Subject");
            marksTable.addHeaderCell("Max Marks");
            marksTable.addHeaderCell("Obtained");
            marksTable.addHeaderCell("Grade");
            
            // Add marks from data
            document.add(marksTable);
            
            // Total and Percentage
            document.add(new Paragraph("Total: " + data.get("totalMarks")).setBold());
            document.add(new Paragraph("Percentage: " + data.get("percentage") + "%").setBold());
            document.add(new Paragraph("Grade: " + data.get("overallGrade")).setBold());
            
            document.close();
            log.info("Report card PDF generated successfully");
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("Error generating report card PDF", e);
            throw new RuntimeException("Failed to generate report card", e);
        }
    }
    
    private void addTableRow(Table table, String key, String value) {
        table.addCell(new Cell().add(new Paragraph(key).setBold()));
        table.addCell(new Cell().add(new Paragraph(value != null ? value : "N/A")));
    }
}

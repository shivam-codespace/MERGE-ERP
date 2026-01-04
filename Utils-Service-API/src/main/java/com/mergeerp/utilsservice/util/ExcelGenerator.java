package com.mergeerp.utilsservice.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ExcelGenerator {
    
    public byte[] generateTimeTableExcel(Map<String, Object> data) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Timetable");
            
            // Header Style
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // Title Row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Class Timetable - " + data.get("className"));
            titleCell.setCellStyle(headerStyle);
            
            // Column Headers
            Row headerRow = sheet.createRow(2);
            String[] headers = {"Day", "Time", "Subject", "Teacher", "Room"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Data rows
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> entries = (List<Map<String, Object>>) data.get("entries");
            int rowNum = 3;
            for (Map<String, Object> entry : entries) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue((String) entry.get("dayOfWeek"));
                row.createCell(1).setCellValue(entry.get("startTime") + " - " + entry.get("endTime"));
                row.createCell(2).setCellValue((String) entry.get("subjectName"));
                row.createCell(3).setCellValue((String) entry.get("teacherName"));
                row.createCell(4).setCellValue((String) entry.get("roomNumber"));
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            log.info("Timetable Excel generated successfully");
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            log.error("Error generating timetable Excel", e);
            throw new RuntimeException("Failed to generate timetable Excel", e);
        }
    }
    
    public byte[] generateAttendanceExcel(Map<String, Object> data) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Attendance");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // Title
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Attendance Report - " + data.get("className"));
            titleCell.setCellStyle(headerStyle);
            
            // Headers
            Row headerRow = sheet.createRow(2);
            String[] headers = {"Date", "Status", "Remarks"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Data rows
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> records = (List<Map<String, Object>>) data.get("records");
            int rowNum = 3;
            for (Map<String, Object> record : records) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue((String) record.get("date"));
                row.createCell(1).setCellValue((String) record.get("status"));
                row.createCell(2).setCellValue((String) record.get("remarks"));
            }
            
            // Summary
            Row summaryRow = sheet.createRow(rowNum + 2);
            summaryRow.createCell(0).setCellValue("Total Present:");
            summaryRow.createCell(1).setCellValue((Integer) data.get("totalPresent"));
            
            Row percentageRow = sheet.createRow(rowNum + 3);
            percentageRow.createCell(0).setCellValue("Attendance %:");
            percentageRow.createCell(1).setCellValue((Double) data.get("percentage"));
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            log.info("Attendance Excel generated successfully");
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            log.error("Error generating attendance Excel", e);
            throw new RuntimeException("Failed to generate attendance Excel", e);
        }
    }
    
    public byte[] generateFeeReportExcel(Map<String, Object> data) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Fee Report");
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // Title
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Fee Report - " + data.get("studentName"));
            titleCell.setCellStyle(headerStyle);
            
            // Headers
            Row headerRow = sheet.createRow(2);
            String[] headers = {"Fee Type", "Amount", "Paid", "Pending", "Due Date", "Status"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Data rows
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> fees = (List<Map<String, Object>>) data.get("fees");
            int rowNum = 3;
            for (Map<String, Object> fee : fees) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue((String) fee.get("feeType"));
                row.createCell(1).setCellValue((Double) fee.get("amount"));
                row.createCell(2).setCellValue((Double) fee.get("paid"));
                row.createCell(3).setCellValue((Double) fee.get("pending"));
                row.createCell(4).setCellValue((String) fee.get("dueDate"));
                row.createCell(5).setCellValue((String) fee.get("status"));
            }
            
            // Total
            Row totalRow = sheet.createRow(rowNum + 1);
            totalRow.createCell(0).setCellValue("Total:");
            totalRow.createCell(1).setCellValue((Double) data.get("totalAmount"));
            totalRow.createCell(2).setCellValue((Double) data.get("totalPaid"));
            totalRow.createCell(3).setCellValue((Double) data.get("totalPending"));
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            log.info("Fee report Excel generated successfully");
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            log.error("Error generating fee report Excel", e);
            throw new RuntimeException("Failed to generate fee report Excel", e);
        }
    }
    
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }
}

package com.mergeerp.gradesservice.util;

import com.mergeerp.gradesservice.exception.InvalidMarksException;
import org.springframework.stereotype.Component;

@Component
public class GradeCalculator {

    public double calculatePercentage(double marksObtained, double totalMarks) {
        if (totalMarks <= 0) {
            throw new InvalidMarksException("Total marks must be greater than zero");
        }
        if (marksObtained < 0) {
            throw new InvalidMarksException("Marks obtained cannot be negative");
        }
        if (marksObtained > totalMarks) {
            throw new InvalidMarksException("Marks obtained cannot exceed total marks");
        }
        return (marksObtained / totalMarks) * 100;
    }

    public String calculateGradeValue(double percentage) {
        if (percentage >= 90) {
            return "A+";
        } else if (percentage >= 80) {
            return "A";
        } else if (percentage >= 70) {
            return "B";
        } else if (percentage >= 60) {
            return "C";
        } else if (percentage >= 50) {
            return "D";
        } else {
            return "F";
        }
    }
}

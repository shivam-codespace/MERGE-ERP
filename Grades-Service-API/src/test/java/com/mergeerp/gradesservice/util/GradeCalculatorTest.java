package com.mergeerp.gradesservice.util;

import com.mergeerp.gradesservice.exception.InvalidMarksException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GradeCalculatorTest {

    private GradeCalculator gradeCalculator;

    @BeforeEach
    void setUp() {
        gradeCalculator = new GradeCalculator();
    }

    @Test
    void testCalculatePercentage_Success() {
        double percentage = gradeCalculator.calculatePercentage(85, 100);
        assertEquals(85.0, percentage);
    }

    @Test
    void testCalculatePercentage_ZeroTotalMarks_ThrowsException() {
        assertThrows(InvalidMarksException.class, () -> 
            gradeCalculator.calculatePercentage(50, 0));
    }

    @Test
    void testCalculatePercentage_NegativeMarks_ThrowsException() {
        assertThrows(InvalidMarksException.class, () -> 
            gradeCalculator.calculatePercentage(-10, 100));
    }

    @Test
    void testCalculatePercentage_MarksExceedTotal_ThrowsException() {
        assertThrows(InvalidMarksException.class, () -> 
            gradeCalculator.calculatePercentage(110, 100));
    }

    @Test
    void testCalculateGradeValue_APlus() {
        String grade = gradeCalculator.calculateGradeValue(95);
        assertEquals("A+", grade);
    }

    @Test
    void testCalculateGradeValue_A() {
        String grade = gradeCalculator.calculateGradeValue(85);
        assertEquals("A", grade);
    }

    @Test
    void testCalculateGradeValue_B() {
        String grade = gradeCalculator.calculateGradeValue(75);
        assertEquals("B", grade);
    }

    @Test
    void testCalculateGradeValue_C() {
        String grade = gradeCalculator.calculateGradeValue(65);
        assertEquals("C", grade);
    }

    @Test
    void testCalculateGradeValue_D() {
        String grade = gradeCalculator.calculateGradeValue(55);
        assertEquals("D", grade);
    }

    @Test
    void testCalculateGradeValue_F() {
        String grade = gradeCalculator.calculateGradeValue(45);
        assertEquals("F", grade);
    }

    @Test
    void testCalculateGradeValue_BoundaryConditions() {
        assertEquals("A+", gradeCalculator.calculateGradeValue(90));
        assertEquals("A", gradeCalculator.calculateGradeValue(80));
        assertEquals("B", gradeCalculator.calculateGradeValue(70));
        assertEquals("C", gradeCalculator.calculateGradeValue(60));
        assertEquals("D", gradeCalculator.calculateGradeValue(50));
        assertEquals("F", gradeCalculator.calculateGradeValue(49.9));
    }
}

package com.exam.result;

public class GradeCalculator {

    public String gradeFor(double percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        if (percentage >= 85) {
            return "A";
        }
        if (percentage >= 70) {
            return "B";
        }
        if (percentage >= 55) {
            return "C";
        }
        if (percentage >= 40) {
            return "D";
        }
        return "F";
    }
}

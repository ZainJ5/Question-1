package com.exam.result;

/**
 * Turns a percentage into a letter grade.
 * Built with Red-Green-Refactor (see GradeCalculatorTest).
 */
public class GradeCalculator {

    private static final double MIN_PERCENTAGE = 0;
    private static final double MAX_PERCENTAGE = 100;
    private static final double A_GRADE = 85;
    private static final double B_GRADE = 70;
    private static final double C_GRADE = 55;
    private static final double D_GRADE = 40;

    public String gradeFor(double percentage) {
        validate(percentage);
        if (percentage >= A_GRADE) {
            return "A";
        }
        if (percentage >= B_GRADE) {
            return "B";
        }
        if (percentage >= C_GRADE) {
            return "C";
        }
        if (percentage >= D_GRADE) {
            return "D";
        }
        return "F";
    }

    private void validate(double percentage) {
        if (percentage < MIN_PERCENTAGE || percentage > MAX_PERCENTAGE) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
    }
}

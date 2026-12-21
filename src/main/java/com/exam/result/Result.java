package com.exam.result;

/**
 * The final result of one student in one exam.
 */
public record Result(String studentId, String examId, int obtainedMarks, int totalMarks,
                     double percentage, String grade) {

    @Override
    public String toString() {
        return String.format("%s %s: %d/%d (%.1f%%) grade %s",
                studentId, examId, obtainedMarks, totalMarks, percentage, grade);
    }
}

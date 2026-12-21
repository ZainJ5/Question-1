package com.exam.submission;

/**
 * Outcome of trying to submit an exam.
 */
public enum SubmissionStatus {
    ACCEPTED,
    DUPLICATE,
    DEADLINE_PASSED,
    STUDENT_NOT_FOUND,
    EXAM_NOT_FOUND
}

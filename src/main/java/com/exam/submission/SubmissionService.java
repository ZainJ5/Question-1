package com.exam.submission;

import com.exam.exam.Exam;
import com.exam.exam.ExamManager;
import com.exam.student.StudentRegistry;

import java.util.Optional;

/**
 * Submission processing module: decides whether a submission is accepted.
 * Dependencies come in through the constructor (low coupling).
 */
public class SubmissionService {

    private final StudentRegistry students;
    private final ExamManager exams;
    private final SubmissionTracker tracker;

    public SubmissionService(StudentRegistry students, ExamManager exams, SubmissionTracker tracker) {
        this.students = students;
        this.exams = exams;
        this.tracker = tracker;
    }

    public SubmissionStatus submit(Submission submission) {
        if (students.findById(submission.studentId()).isEmpty()) {
            return SubmissionStatus.STUDENT_NOT_FOUND;
        }
        Optional<Exam> exam = exams.findById(submission.examId());
        if (exam.isEmpty()) {
            return SubmissionStatus.EXAM_NOT_FOUND;
        }
        if (!exam.get().isOpenAt(submission.submittedAt())) {
            return SubmissionStatus.DEADLINE_PASSED;
        }
        if (!tracker.markSubmitted(submission.studentId(), submission.examId())) {
            return SubmissionStatus.DUPLICATE;
        }
        return SubmissionStatus.ACCEPTED;
    }
}

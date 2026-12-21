package com.exam.submission;

import com.exam.exam.Exam;
import com.exam.exam.ExamManager;
import com.exam.exam.Question;
import com.exam.student.Student;
import com.exam.student.StudentRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SubmissionServiceTest {

    private static final LocalDateTime DEADLINE = LocalDateTime.of(2026, 12, 21, 12, 0);
    private static final Map<String, String> ANSWERS = Map.of("Q1", "4");

    private SubmissionService service;

    @BeforeEach
    void setUp() {
        StudentRegistry students = new StudentRegistry();
        students.register(new Student("S1", "Ali"));
        ExamManager exams = new ExamManager();
        exams.addExam(new Exam("E1", "Java Basics", List.of(new Question("Q1", "2 + 2", "4", 10)), DEADLINE));
        service = new SubmissionService(students, exams, new SubmissionTracker());
    }

    private Submission submissionAt(String studentId, String examId, LocalDateTime time) {
        return new Submission(studentId, examId, ANSWERS, time);
    }

    @Test
    void validSubmissionShouldBeAccepted() {
        assertEquals(SubmissionStatus.ACCEPTED, service.submit(submissionAt("S1", "E1", DEADLINE.minusHours(1))));
    }

    @Test
    void duplicateSubmissionShouldBeRejected() {
        service.submit(submissionAt("S1", "E1", DEADLINE.minusHours(1)));

        assertEquals(SubmissionStatus.DUPLICATE, service.submit(submissionAt("S1", "E1", DEADLINE.minusMinutes(5))));
    }

    @Test
    void submissionAtDeadlineShouldBeAccepted() {
        assertEquals(SubmissionStatus.ACCEPTED, service.submit(submissionAt("S1", "E1", DEADLINE)));
    }

    @Test
    void submissionAfterDeadlineShouldBeRejected() {
        assertEquals(SubmissionStatus.DEADLINE_PASSED,
                service.submit(submissionAt("S1", "E1", DEADLINE.plusSeconds(1))));
    }

    @Test
    void lateSubmissionShouldNotBlockAnOnTimeOne() {
        service.submit(submissionAt("S1", "E1", DEADLINE.plusMinutes(1)));

        assertEquals(SubmissionStatus.ACCEPTED, service.submit(submissionAt("S1", "E1", DEADLINE)));
    }

    @Test
    void unknownStudentShouldBeRejected() {
        assertEquals(SubmissionStatus.STUDENT_NOT_FOUND, service.submit(submissionAt("S99", "E1", DEADLINE)));
    }

    @Test
    void unknownExamShouldBeRejected() {
        assertEquals(SubmissionStatus.EXAM_NOT_FOUND, service.submit(submissionAt("S1", "E99", DEADLINE)));
    }
}

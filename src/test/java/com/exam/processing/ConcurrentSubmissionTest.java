package com.exam.processing;

import com.exam.exam.Exam;
import com.exam.exam.ExamManager;
import com.exam.exam.Question;
import com.exam.result.AiAnswerEvaluator;
import com.exam.result.GradeCalculator;
import com.exam.result.ResultRepository;
import com.exam.result.ResultService;
import com.exam.student.Student;
import com.exam.student.StudentRegistry;
import com.exam.submission.Submission;
import com.exam.submission.SubmissionService;
import com.exam.submission.SubmissionStatus;
import com.exam.submission.SubmissionTracker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Many students submitting at the same time.
 */
class ConcurrentSubmissionTest {

    private static final int STUDENTS = 40;
    private static final LocalDateTime DEADLINE = LocalDateTime.of(2026, 12, 21, 12, 0);
    private static final Map<String, String> ALL_CORRECT = Map.of("Q1", "final", "Q2", "0");

    private ResultRepository results;
    private SubmissionService submissionService;
    private ResultService resultService;
    private ExecutorService evaluationPool;

    @BeforeEach
    void setUp() {
        StudentRegistry students = new StudentRegistry();
        for (int i = 1; i <= STUDENTS; i++) {
            students.register(new Student("S" + i, "Student " + i));
        }
        ExamManager exams = new ExamManager();
        exams.addExam(new Exam("E1", "Java", List.of(
                new Question("Q1", "Constant keyword?", "final", 5),
                new Question("Q2", "Default int?", "0", 5)), DEADLINE));

        results = new ResultRepository();
        evaluationPool = Executors.newFixedThreadPool(4);
        submissionService = new SubmissionService(students, exams, new SubmissionTracker());
        resultService = new ResultService(exams, new AiAnswerEvaluator(), new GradeCalculator(),
                results, evaluationPool);
    }

    @AfterEach
    void tearDown() {
        evaluationPool.shutdown();
    }

    private List<Submission> oneSubmissionPerStudent() {
        List<Submission> submissions = new ArrayList<>();
        for (int i = 1; i <= STUDENTS; i++) {
            submissions.add(new Submission("S" + i, "E1", ALL_CORRECT, DEADLINE.minusMinutes(1)));
        }
        return submissions;
    }

    private long count(List<SubmissionStatus> statuses, SubmissionStatus status) {
        return statuses.stream().filter(s -> s == status).count();
    }

    @Test
    void everyStudentShouldGetOneCorrectResult() throws InterruptedException {
        ExamProcessingService processing = new ExamProcessingService(submissionService, resultService, 8);

        List<SubmissionStatus> statuses = processing.processAll(oneSubmissionPerStudent()).join();
        processing.shutdown();

        assertEquals(STUDENTS, count(statuses, SubmissionStatus.ACCEPTED));
        assertEquals(STUDENTS, results.findAll().size());
        results.findAll().forEach(r -> assertEquals(10, r.obtainedMarks()));
    }

    @RepeatedTest(5)
    void sameStudentSubmittingManyTimesAtOnceShouldBeAcceptedOnlyOnce() throws InterruptedException {
        List<Submission> sameStudent = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            sameStudent.add(new Submission("S1", "E1", ALL_CORRECT, DEADLINE.minusMinutes(1)));
        }
        ExamProcessingService processing = new ExamProcessingService(submissionService, resultService, 8);

        List<SubmissionStatus> statuses = processing.processAll(sameStudent).join();
        processing.shutdown();

        assertEquals(1, count(statuses, SubmissionStatus.ACCEPTED));
        assertEquals(19, count(statuses, SubmissionStatus.DUPLICATE));
        assertEquals(1, results.findAll().size());
    }

    @Test
    void lateSubmissionsShouldBeRejectedEvenUnderLoad() throws InterruptedException {
        List<Submission> late = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            late.add(new Submission("S" + i, "E1", ALL_CORRECT, DEADLINE.plusSeconds(i)));
        }
        ExamProcessingService processing = new ExamProcessingService(submissionService, resultService, 8);

        List<SubmissionStatus> statuses = processing.processAll(late).join();
        processing.shutdown();

        assertEquals(10, count(statuses, SubmissionStatus.DEADLINE_PASSED));
        assertEquals(0, results.findAll().size());
    }

    @Test
    void producerConsumerShouldProcessEverySubmission() throws InterruptedException {
        SubmissionQueue queue = new SubmissionQueue(submissionService, resultService, 5, 3);
        queue.start();
        for (Submission submission : oneSubmissionPerStudent()) {
            queue.submit(submission);
        }
        for (int i = 1; i <= 10; i++) {
            queue.submit(new Submission("S" + i, "E1", ALL_CORRECT, DEADLINE)); // duplicates
        }
        queue.shutdown();

        assertEquals(STUDENTS + 10, queue.processedCount());
        assertEquals(STUDENTS, queue.countOf(SubmissionStatus.ACCEPTED));
        assertEquals(10, queue.countOf(SubmissionStatus.DUPLICATE));
        assertEquals(STUDENTS, results.findAll().size());
    }
}

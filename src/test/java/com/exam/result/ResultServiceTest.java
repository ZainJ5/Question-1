package com.exam.result;

import com.exam.exam.Exam;
import com.exam.exam.ExamManager;
import com.exam.exam.Question;
import com.exam.submission.Submission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Result calculation tests. Exam: Q1 = 4 marks, Q2 = 3 marks, Q3 = 3 marks (total 10).
 */
class ResultServiceTest {

    private static final LocalDateTime DEADLINE = LocalDateTime.of(2026, 12, 21, 12, 0);

    private ResultRepository repository;
    private ResultService service;
    private ExecutorService executor;

    @BeforeEach
    void setUp() {
        ExamManager exams = new ExamManager();
        exams.addExam(new Exam("E1", "Java Basics", List.of(
                new Question("Q1", "Keyword for a constant?", "final", 4),
                new Question("Q2", "Default value of int?", "0", 3),
                new Question("Q3", "Parent of all classes?", "Object", 3)), DEADLINE));
        repository = new ResultRepository();
        executor = Executors.newSingleThreadExecutor();
        service = new ResultService(exams, new AiAnswerEvaluator(), new GradeCalculator(), repository, executor);
    }

    @AfterEach
    void tearDown() {
        executor.shutdown();
    }

    private Result resultFor(Map<String, String> answers) {
        return service.generateResult(new Submission("S1", "E1", answers, DEADLINE)).join();
    }

    @Test
    void allCorrectAnswersShouldGiveFullMarks() {
        Result result = resultFor(Map.of("Q1", "final", "Q2", "0", "Q3", "Object"));

        assertEquals(10, result.obtainedMarks());
        assertEquals(100.0, result.percentage());
        assertEquals("A", result.grade());
    }

    @Test
    void partlyCorrectAnswersShouldGivePartialMarks() {
        Result result = resultFor(Map.of("Q1", "final", "Q2", "1", "Q3", "Object"));

        assertEquals(7, result.obtainedMarks());
        assertEquals(70.0, result.percentage());
        assertEquals("B", result.grade());
    }

    @Test
    void unansweredQuestionsShouldGiveZeroMarks() {
        Result result = resultFor(Map.of("Q2", "0"));

        assertEquals(3, result.obtainedMarks());
        assertEquals("F", result.grade());
    }

    @Test
    void evaluatorShouldIgnoreCaseSpacesAndFullStop() {
        Result result = resultFor(Map.of("Q1", "  FINAL ", "Q2", "0.", "Q3", "object"));

        assertEquals(10, result.obtainedMarks());
    }

    @Test
    void resultShouldBeSavedInRepository() {
        resultFor(Map.of("Q1", "final"));

        assertTrue(repository.find("S1", "E1").isPresent());
    }

    @Test
    void secondResultForSameStudentShouldNotReplaceTheFirst() {
        resultFor(Map.of("Q1", "final", "Q2", "0", "Q3", "Object"));
        Result second = resultFor(Map.of());

        assertEquals(10, second.obtainedMarks());
        assertEquals(1, repository.findAll().size());
    }
}

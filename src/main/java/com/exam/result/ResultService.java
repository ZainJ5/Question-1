package com.exam.result;

import com.exam.exam.Exam;
import com.exam.exam.ExamManager;
import com.exam.exam.Question;
import com.exam.submission.Submission;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Result generation module. Evaluates answers in the background with CompletableFuture:
 *   evaluate answers (async) -> build result -> save result
 */
public class ResultService {

    private final ExamManager exams;
    private final AnswerEvaluator evaluator;
    private final GradeCalculator gradeCalculator;
    private final ResultRepository repository;
    private final Executor executor;

    public ResultService(ExamManager exams, AnswerEvaluator evaluator, GradeCalculator gradeCalculator,
                         ResultRepository repository, Executor executor) {
        this.exams = exams;
        this.evaluator = evaluator;
        this.gradeCalculator = gradeCalculator;
        this.repository = repository;
        this.executor = executor;
    }

    public CompletableFuture<Result> generateResult(Submission submission) {
        Exam exam = exams.findById(submission.examId())
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + submission.examId()));

        return CompletableFuture
                .supplyAsync(() -> totalMarks(exam, submission), executor)
                .thenApply(marks -> buildResult(exam, submission, marks))
                .thenApply(repository::save);
    }

    private int totalMarks(Exam exam, Submission submission) {
        int marks = 0;
        for (Question question : exam.getQuestions()) {
            marks += evaluator.evaluate(question, submission.answers().get(question.getId()));
        }
        return marks;
    }

    private Result buildResult(Exam exam, Submission submission, int obtainedMarks) {
        int totalMarks = exam.getTotalMarks();
        double percentage = obtainedMarks * 100.0 / totalMarks;
        String grade = gradeCalculator.gradeFor(percentage);
        return new Result(submission.studentId(), exam.getId(), obtainedMarks, totalMarks, percentage, grade);
    }
}

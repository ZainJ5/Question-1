package com.exam;

import com.exam.exam.Exam;
import com.exam.exam.ExamManager;
import com.exam.exam.Question;
import com.exam.processing.ExamProcessingService;
import com.exam.processing.SubmissionQueue;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Demo: many students submit their exams at the same time.
 */
@SuppressWarnings("PMD.SystemPrintln") // console output is the purpose of this demo class
public final class Main {

    private static final int STUDENTS = 20;
    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final LocalDateTime DEADLINE = NOW.plusHours(1);

    private Main() {
    }

    public static void main(String[] args) throws InterruptedException {
        StudentRegistry students = new StudentRegistry();
        for (int i = 1; i <= STUDENTS; i++) {
            students.register(new Student("S" + i, "Student " + i));
        }

        ExamManager exams = new ExamManager();
        List<Question> questions = List.of(
                new Question("Q1", "Keyword for a constant?", "final", 3),
                new Question("Q2", "Default value of int?", "0", 2),
                new Question("Q3", "Parent of all classes?", "Object", 3),
                new Question("Q4", "Interface for a thread task?", "Runnable", 2));
        exams.addExam(new Exam("JAVA-MID", "Java Midterm", questions, DEADLINE));
        exams.addExam(new Exam("JAVA-QUIZ", "Java Quiz", questions, DEADLINE));

        ResultRepository results = new ResultRepository();
        ExecutorService evaluationPool = Executors.newFixedThreadPool(4);
        ResultService resultService = new ResultService(exams, new AiAnswerEvaluator(),
                new GradeCalculator(), results, evaluationPool);
        SubmissionService submissionService = new SubmissionService(students, exams, new SubmissionTracker());

        runThreadPoolDemo(submissionService, resultService);
        runProducerConsumerDemo(submissionService, resultService);
        evaluationPool.shutdown();

        System.out.println();
        System.out.println("=== Sample results (JAVA-MID) ===");
        results.findAll().stream()
                .filter(r -> "JAVA-MID".equals(r.examId()))
                .sorted((a, b) -> Integer.compare(Integer.parseInt(a.studentId().substring(1)),
                        Integer.parseInt(b.studentId().substring(1))))
                .limit(6)
                .forEach(System.out::println);
        System.out.println("Total results generated: " + results.findAll().size());
    }

    /** 20 students + 3 duplicate tries + 2 late submissions, all at once on 4 threads. */
    private static void runThreadPoolDemo(SubmissionService submissionService, ResultService resultService)
            throws InterruptedException {
        System.out.println("=== Thread pool + CompletableFuture demo (JAVA-MID) ===");
        List<Submission> submissions = new ArrayList<>();
        for (int i = 1; i <= STUDENTS - 2; i++) {
            submissions.add(new Submission("S" + i, "JAVA-MID", answersOf(i), NOW));
        }
        for (int i = 1; i <= 3; i++) {
            submissions.add(new Submission("S" + i, "JAVA-MID", answersOf(i), NOW.plusMinutes(5)));
        }
        submissions.add(new Submission("S19", "JAVA-MID", answersOf(19), DEADLINE.plusMinutes(1)));
        submissions.add(new Submission("S20", "JAVA-MID", answersOf(20), DEADLINE.plusMinutes(2)));

        ExamProcessingService processing = new ExamProcessingService(submissionService, resultService, 4);
        List<SubmissionStatus> statuses = processing.processAll(submissions).join();
        processing.shutdown();

        Map<SubmissionStatus, Integer> counts = new HashMap<>();
        statuses.forEach(s -> counts.merge(s, 1, Integer::sum));
        System.out.println(submissions.size() + " submissions -> " + counts);
    }

    /** 3 exam halls (producers) send submissions; 2 consumer threads process them. */
    private static void runProducerConsumerDemo(SubmissionService submissionService,
                                                ResultService resultService) throws InterruptedException {
        System.out.println();
        System.out.println("=== Producer-Consumer demo (JAVA-QUIZ) ===");
        SubmissionQueue queue = new SubmissionQueue(submissionService, resultService, 5, 2);
        queue.start();

        List<Thread> halls = new ArrayList<>();
        for (int h = 0; h < 3; h++) {
            final int first = h * 5 + 1;
            Thread hall = new Thread(() -> sendFromHall(queue, first, first + 4), "Exam-Hall-" + (h + 1));
            halls.add(hall);
            hall.start();
        }
        for (Thread hall : halls) {
            hall.join();
        }
        queue.submit(new Submission("S1", "JAVA-QUIZ", answersOf(1), NOW)); // duplicate
        queue.shutdown();

        System.out.println("Processed: " + queue.processedCount()
                + ", accepted: " + queue.countOf(SubmissionStatus.ACCEPTED)
                + ", duplicates: " + queue.countOf(SubmissionStatus.DUPLICATE));
    }

    private static void sendFromHall(SubmissionQueue queue, int from, int to) {
        try {
            for (int i = from; i <= to; i++) {
                queue.submit(new Submission("S" + i, "JAVA-QUIZ", answersOf(i), NOW));
                System.out.println(Thread.currentThread().getName() + " sent submission of S" + i);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Gives each student a different but repeatable mix of right and wrong answers. */
    private static Map<String, String> answersOf(int student) {
        return Map.of(
                "Q1", student % 2 == 0 ? "final" : "static",
                "Q2", "0",
                "Q3", student % 3 == 0 ? "Class" : "object",
                "Q4", student % 4 == 0 ? "Thread" : "Runnable");
    }
}

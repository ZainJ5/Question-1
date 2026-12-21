package com.exam.exam;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Examination management module: keeps all exams.
 */
public class ExamManager {

    private final Map<String, Exam> exams = new ConcurrentHashMap<>();

    public void addExam(Exam exam) {
        if (exam == null) {
            throw new IllegalArgumentException("Exam cannot be null.");
        }
        exams.put(exam.getId(), exam);
    }

    public Optional<Exam> findById(String examId) {
        if (examId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(exams.get(examId));
    }
}

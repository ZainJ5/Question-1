package com.exam.result;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores results. putIfAbsent makes sure a student gets only ONE result per exam,
 * even if two threads try to save at the same time.
 */
public class ResultRepository {

    private final Map<String, Result> results = new ConcurrentHashMap<>();

    /** Saves the result and returns the stored one (the first result always wins). */
    public Result save(Result result) {
        Result existing = results.putIfAbsent(key(result.studentId(), result.examId()), result);
        return existing == null ? result : existing;
    }

    public Optional<Result> find(String studentId, String examId) {
        return Optional.ofNullable(results.get(key(studentId, examId)));
    }

    public List<Result> findAll() {
        return List.copyOf(results.values());
    }

    private String key(String studentId, String examId) {
        return studentId + ":" + examId;
    }
}

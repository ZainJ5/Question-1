package com.exam.submission;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * A student's answers for one exam. answers maps question id to the answer text.
 * Immutable (defensive copy), so it is safe to pass between threads.
 */
public record Submission(String studentId, String examId, Map<String, String> answers,
                         LocalDateTime submittedAt) {

    public Submission {
        answers = Map.copyOf(answers);
    }
}

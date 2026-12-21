package com.exam.exam;

import java.time.LocalDateTime;
import java.util.List;

/**
 * An examination with its questions and a submission deadline.
 */
public final class Exam {

    private final String id;
    private final String title;
    private final List<Question> questions;
    private final LocalDateTime deadline;

    public Exam(String id, String title, List<Question> questions, LocalDateTime deadline) {
        this.id = requireId(id);
        this.title = title;
        this.questions = requireQuestions(questions);
        this.deadline = requireDeadline(deadline);
    }

    private static String requireId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Exam id is required.");
        }
        return id;
    }

    private static List<Question> requireQuestions(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("An exam needs at least one question.");
        }
        return List.copyOf(questions);
    }

    private static LocalDateTime requireDeadline(LocalDateTime deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Deadline is required.");
        }
        return deadline;
    }

    /** A submission made exactly at the deadline is still accepted. */
    public boolean isOpenAt(LocalDateTime time) {
        return !time.isAfter(deadline);
    }

    public int getTotalMarks() {
        return questions.stream().mapToInt(Question::getMarks).sum();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }
}

package com.exam.exam;

/**
 * One exam question with its correct answer and marks.
 */
public final class Question {

    private final String id;
    private final String text;
    private final String correctAnswer;
    private final int marks;

    public Question(String id, String text, String correctAnswer, int marks) {
        if (marks <= 0) {
            throw new IllegalArgumentException("Marks must be greater than zero.");
        }
        this.id = id;
        this.text = text;
        this.correctAnswer = correctAnswer;
        this.marks = marks;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public int getMarks() {
        return marks;
    }
}

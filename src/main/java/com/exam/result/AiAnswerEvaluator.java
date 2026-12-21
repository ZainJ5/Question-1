package com.exam.result;

import com.exam.exam.Question;

import java.util.Locale;

/**
 * A simple stand-in for an AI answer checker. It "understands" small differences
 * in writing: case, extra spaces and a trailing full stop do not matter.
 */
public class AiAnswerEvaluator implements AnswerEvaluator {

    @Override
    public int evaluate(Question question, String answer) {
        if (answer == null || answer.isBlank()) {
            return 0;
        }
        boolean correct = normalize(answer).equals(normalize(question.getCorrectAnswer()));
        return correct ? question.getMarks() : 0;
    }

    private String normalize(String text) {
        String cleaned = text.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        return cleaned.endsWith(".") ? cleaned.substring(0, cleaned.length() - 1) : cleaned;
    }
}

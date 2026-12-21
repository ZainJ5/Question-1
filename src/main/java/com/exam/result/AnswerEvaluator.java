package com.exam.result;

import com.exam.exam.Question;

/**
 * Evaluates one answer and returns the marks earned.
 * An interface, so a real AI model can replace the simple one later (low coupling).
 */
public interface AnswerEvaluator {

    int evaluate(Question question, String answer);
}

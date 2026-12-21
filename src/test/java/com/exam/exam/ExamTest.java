package com.exam.exam;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Examination deadline tests (boundary values around the deadline).
 */
class ExamTest {

    private static final LocalDateTime DEADLINE = LocalDateTime.of(2026, 12, 21, 12, 0);

    private final Exam exam = new Exam("E1", "Java Basics",
            List.of(new Question("Q1", "2 + 2 = ?", "4", 5),
                    new Question("Q2", "Keyword for a constant?", "final", 5)),
            DEADLINE);

    @Test
    void submissionBeforeDeadlineShouldBeAllowed() {
        assertTrue(exam.isOpenAt(DEADLINE.minusMinutes(30)));
    }

    @Test
    void submissionExactlyAtDeadlineShouldBeAllowed() {
        assertTrue(exam.isOpenAt(DEADLINE));
    }

    @Test
    void submissionOneSecondAfterDeadlineShouldBeRejected() {
        assertFalse(exam.isOpenAt(DEADLINE.plusSeconds(1)));
    }

    @Test
    void totalMarksShouldBeSumOfQuestionMarks() {
        assertEquals(10, exam.getTotalMarks());
    }

    @Test
    void examWithoutQuestionsShouldBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Exam("E2", "Empty", List.of(), DEADLINE));
    }
}

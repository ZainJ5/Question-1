package com.exam.result;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Written FIRST with Red-Green-Refactor.
 * Grades: A >= 85, B >= 70, C >= 55, D >= 40, otherwise F.
 * Each grade boundary is tested on both sides.
 */
class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest
    @CsvSource({
            "100, A", "85, A", "84.9, B",
            "70, B", "69.9, C",
            "55, C", "54.9, D",
            "40, D", "39.9, F",
            "0, F"
    })
    void shouldGiveCorrectGradeAtEachBoundary(double percentage, String expectedGrade) {
        assertEquals(expectedGrade, calculator.gradeFor(percentage));
    }

    @Test
    void negativePercentageShouldBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.gradeFor(-1));
    }

    @Test
    void percentageAbove100ShouldBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.gradeFor(100.1));
    }
}

package gpa.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class GpaCalculatorTest {
    private final GradeScale four = GradeScale.fourPoint();

    private static Course letter(String hours, String grade) {
        return new Course("مادة", hours, false, grade);
    }

    @Test
    void termGpaIsWeightedByHours() {
        var calc = new GpaCalculator(List.of(letter("3", "A"), letter("4", "B+")), four);
        assertEquals(25.2 / 7, calc.termGpa(), 1e-9); // (3×4.0 + 4×3.3) ÷ 7
        assertEquals("3.60", Numbers.twoDecimals(calc.termGpa()));
    }

    @Test
    void cumulativeAddsPreviousTerms() {
        var calc = new GpaCalculator(List.of(letter("3", "A")), four);
        assertEquals((12 + 90) / 33.0, calc.cumulativeGpa(3, 30), 1e-9);
    }

    @Test
    void incompleteCoursesAreSkipped() {
        var calc = new GpaCalculator(List.of(letter("3", "A"), letter("x", "B"), letter("0", "B"), letter("3", "")), four);
        assertEquals(3, calc.getSkipped());
        assertEquals(4, calc.termGpa(), 1e-9);
    }

    @Test
    void emptyListHasNoResult() {
        assertFalse(new GpaCalculator(List.of(), four).hasResult());
    }

    @Test
    void failingGradeStillCountsItsHours() {
        assertEquals(2, new GpaCalculator(List.of(letter("3", "A"), letter("3", "F")), four).termGpa(), 1e-9);
    }

    @Test
    void scoreMapsToLetterAtBoundaries() {
        assertEquals("A+", four.byScore(100).getLetter());
        assertEquals("C+", four.byScore(73).getLetter());
        assertEquals("C", four.byScore(72.9).getLetter());
        assertEquals("F", four.byScore(0).getLetter());
        assertNull(four.byScore(101));
        assertNull(four.byScore(Double.NaN));
    }

    @Test
    void fivePointScaleHasNoMinusGrades() {
        assertNull(GradeScale.fivePoint().byLetter("A-"));
        assertEquals(4.75, GradeScale.fivePoint().byLetter("A").getPoints());
    }

    @Test
    void parsesArabicDigits() {
        assertEquals(3.5, Numbers.parse(" ٣٫٥ "));
        assertTrue(Double.isNaN(Numbers.parse("-3")));
        assertTrue(Double.isNaN(Numbers.parse("")));
        assertTrue(Double.isNaN(Numbers.parse("1.2.3")));
    }

    @Test
    void formatsNumbers() {
        assertEquals("3.05", Numbers.twoDecimals(3.05));
        assertEquals("13.2", Numbers.compact(13.2));
        assertEquals("12", Numbers.compact(12));
        assertEquals("0", Numbers.compact(0));
    }
}

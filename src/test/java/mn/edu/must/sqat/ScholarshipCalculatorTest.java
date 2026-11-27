package mn.edu.must.sqat;

// Lab 11 test suite.
// B1: the starter's weak assertions (assertNotNull, assertTrue(range)) replaced by EXACT-value assertEquals.
//     Same inputs as the starter - only the oracle got stronger.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    private static final double EPS = 1e-9;

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ---- letterGrade: exact letter for every range ----

    @Test
    void letterGrade_eachRange_returnsExactLetter() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // ---- gpa: exact average (A=4, B=3, C=2, D=1, F=0) ----

    @Test
    void gpa_exactAverage() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), EPS);   // (4 + 3) / 2
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), EPS);   // (2 + 1) / 2
        assertEquals(0.0, calc.gpa(new double[]{40}), EPS);       // F = 0
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    // ---- scholarship: exact percent for every rule ----

    @Test
    void scholarship_eachRule_returnsExactPercent() {
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70, calc.scholarship(3.5, 13, false));
        assertEquals(50, calc.scholarship(3.1, 5, false));
        assertEquals(0, calc.scholarship(2.0, 1, false));
        assertEquals(0, calc.scholarship(4.0, 20, true));         // violation wins over a perfect record
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }
}

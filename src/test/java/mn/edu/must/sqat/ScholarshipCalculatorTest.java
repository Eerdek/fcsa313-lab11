package mn.edu.must.sqat;

// Lab 11 test suite.
// B1: the starter's weak assertions (assertNotNull, assertTrue(range)) replaced by EXACT-value assertEquals.
//     Same inputs as the starter - only the oracle got stronger.
// B2: boundary-value tests added at the end of the class.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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

    // =====================================================================================
    // B2: boundary-value tests (spec edges). Display names in Latin - Windows console safe.
    // =====================================================================================

    @ParameterizedTest(name = "letterGrade({0}) = {1}")
    @CsvSource({
            "100,   A",
            "90,    A",
            "89.99, B",
            "80,    B",
            "79.99, C",
            "70,    C",
            "69.99, D",
            "60,    D",
            "59.99, F",
            "0,     F"
    })
    void letterGrade_boundaries_matchSpec(double score, String expected) {
        assertEquals(expected, calc.letterGrade(score));
    }

    @ParameterizedTest(name = "letterGrade({0}) throws")
    @ValueSource(doubles = {-0.01, 100.01})
    void letterGrade_justOutsideRange_throws(double score) {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(score));
    }

    @Test
    void gpa_everyLetterOfTheSwitch() {
        assertEquals(4.0, calc.gpa(new double[]{95}), EPS);   // A
        assertEquals(3.0, calc.gpa(new double[]{85}), EPS);   // B
        assertEquals(2.0, calc.gpa(new double[]{75}), EPS);   // C
        assertEquals(1.0, calc.gpa(new double[]{65}), EPS);   // D
        assertEquals(0.0, calc.gpa(new double[]{30}), EPS);   // F (default)
        assertEquals(2.0, calc.gpa(new double[]{95, 85, 75, 65, 30}), EPS); // (4+3+2+1+0)/5
    }

    @ParameterizedTest(name = "scholarship({0}, {1}, false) = {2}")
    @CsvSource({
            "3.8,  15, 100",   // both edges of rule 1 exactly
            "3.79, 15, 70",    // gpa just below 3.8, credits enough  -> rule 2
            "3.8,  14, 70",    // gpa enough, credits just below 15  -> rule 2
            "3.4,  12, 70",    // both edges of rule 2 exactly
            "3.39, 12, 50",    // gpa just below 3.4                 -> rule 3
            "3.4,  11, 50",    // credits just below 12              -> rule 3
            "3.0,  0,  50",    // rule 3 edge, minimum credits
            "2.99, 20, 0",     // just below 3.0
            "0.0,  0,  0",     // lowest valid input
            "4.0,  15, 100",   // highest valid gpa
            "4.0,  0,  50"     // highest gpa, zero credits
    })
    void scholarship_boundaries_matchSpec(double gpa, int credits, int expected) {
        assertEquals(expected, calc.scholarship(gpa, credits, false));
    }

    @ParameterizedTest(name = "scholarship({0}, {1}, false) throws")
    @CsvSource({
            "-0.01, 10",       // gpa just below 0
            "4.01,  10",       // gpa just above 4
            "3.0,   -1"        // credits just below 0
    })
    void scholarship_justOutsideInputLimits_throws(double gpa, int credits) {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(gpa, credits, false));
    }
}

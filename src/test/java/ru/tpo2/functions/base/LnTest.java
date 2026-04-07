package ru.tpo2.functions.base;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class LnTest {

    private static final double EPS = 1e-6;
    private Ln ln;

    @BeforeEach
    void setUp() {
        ln = new Ln();
    }

    @Test
    @DisplayName("ln(1) = 0")
    void testLnOne() {
        assertEquals(0.0, ln.calculate(1.0, EPS), 1e-6);
    }

    @ParameterizedTest
    @CsvSource({
        "2.718281828459045, 1.0",   // e
        "0.5, -0.6931471806",
        "2.0, 0.6931471806",
        "10.0, 2.302585093",
        "0.1, -2.302585093",
        "3.0, 1.0986122887",
        "5.0, 1.6094379124",
    })
    @DisplayName("ln at known values")
    void testKnownValues(double x, double expected) {
        assertEquals(expected, ln.calculate(x, EPS), 1e-4);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, -100.0})
    @DisplayName("ln of non-positive returns NaN")
    void testInvalidDomain(double x) {
        assertTrue(Double.isNaN(ln.calculate(x, EPS)));
    }

    @Test
    @DisplayName("ln(+inf) = +inf")
    void testInfinity() {
        assertEquals(Double.POSITIVE_INFINITY, ln.calculate(Double.POSITIVE_INFINITY, EPS));
    }
}

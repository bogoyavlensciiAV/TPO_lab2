package ru.tpo2.functions.base;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class SinTest {

    private static final double EPS = 1e-6;
    private Sin sin;

    @BeforeEach
    void setUp() {
        sin = new Sin();
    }

    @ParameterizedTest
    @CsvSource({
        "0.0, 0.0",
        "1.5707963267948966, 1.0",    // π/2
        "3.141592653589793, 0.0",      // π
        "4.71238898038469, -1.0",      // 3π/2
        "6.283185307179586, 0.0",      // 2π
        "-1.5707963267948966, -1.0",   // -π/2
        "-3.141592653589793, 0.0",     // -π
    })
    @DisplayName("sin at key points")
    void testKeyPoints(double x, double expected) {
        assertEquals(expected, sin.calculate(x, EPS), 1e-4);
    }

    @ParameterizedTest
    @CsvSource({
        "0.5, 0.4794255386",
        "1.0, 0.8414709848",
        "-0.5, -0.4794255386",
        "-1.0, -0.8414709848",
        "2.0, 0.9092974268",
        "-2.5, -0.5984721441",
    })
    @DisplayName("sin at arbitrary points")
    void testArbitraryPoints(double x, double expected) {
        assertEquals(expected, sin.calculate(x, EPS), 1e-4);
    }

    @ParameterizedTest
    @ValueSource(doubles = {10, 20, 50, -10, -20, -50})
    @DisplayName("sin for large arguments stays in [-1, 1]")
    void testLargeArguments(double x) {
        double result = sin.calculate(x, EPS);
        assertTrue(result >= -1.0 && result <= 1.0);
        assertEquals(Math.sin(x), result, 1e-3);
    }
}

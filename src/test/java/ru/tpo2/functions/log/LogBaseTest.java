package ru.tpo2.functions.log;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import ru.tpo2.functions.MathFunction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class LogBaseTest {

    private static final double EPS = 1e-6;

    private MathFunction createLnStub() {
        MathFunction stub = Mockito.mock(MathFunction.class);
        when(stub.calculate(anyDouble(), eq(EPS))).thenAnswer(inv -> Math.log((double) inv.getArgument(0)));
        return stub;
    }

    @ParameterizedTest
    @CsvSource({
        "2, 8.0, 3.0",
        "2, 1.0, 0.0",
        "2, 0.5, -1.0",
        "10, 100.0, 2.0",
        "10, 1.0, 0.0",
        "10, 0.1, -1.0",
        "5, 25.0, 2.0",
        "5, 1.0, 0.0",
        "3, 27.0, 3.0",
        "3, 1.0, 0.0",
    })
    @DisplayName("log_b(x) at known values")
    void testKnownValues(double base, double x, double expected) {
        LogBase log = new LogBase(createLnStub(), base);
        assertEquals(expected, log.calculate(x, EPS), 1e-4);
    }

    @Test
    @DisplayName("log of non-positive returns NaN")
    void testInvalidDomain() {
        LogBase log = new LogBase(createLnStub(), 2);
        assertTrue(Double.isNaN(log.calculate(0.0, EPS)));
        assertTrue(Double.isNaN(log.calculate(-1.0, EPS)));
    }

    @Test
    @DisplayName("invalid base throws exception")
    void testInvalidBase() {
        assertThrows(IllegalArgumentException.class, () -> new LogBase(createLnStub(), 1));
        assertThrows(IllegalArgumentException.class, () -> new LogBase(createLnStub(), 0));
        assertThrows(IllegalArgumentException.class, () -> new LogBase(createLnStub(), -2));
    }

    @Test
    @DisplayName("log returns NaN when ln(base) is near zero")
    void testLnBaseNearZero() {
        MathFunction lnStub = Mockito.mock(MathFunction.class);
        when(lnStub.calculate(eq(2.0), eq(EPS))).thenReturn(1.0);
        when(lnStub.calculate(eq(1.001), eq(EPS))).thenReturn(0.0);
        LogBase log = new LogBase(lnStub, 1.001);
        assertTrue(Double.isNaN(log.calculate(2.0, EPS)));
    }
}

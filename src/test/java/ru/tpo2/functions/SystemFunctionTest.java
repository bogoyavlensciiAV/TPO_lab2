package ru.tpo2.functions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class SystemFunctionTest {

    private static final double EPS = 1e-6;
    private MathFunction cotStub, secStub;
    private MathFunction lnStub, log3Stub, log10Stub;

    @BeforeEach
    void setUp() {
        cotStub = Mockito.mock(MathFunction.class);
        secStub = Mockito.mock(MathFunction.class);
        lnStub = Mockito.mock(MathFunction.class);
        log3Stub = Mockito.mock(MathFunction.class);
        log10Stub = Mockito.mock(MathFunction.class);
    }

    private void setupTrigStubs(double x) {
        when(cotStub.calculate(eq(x), anyDouble())).thenReturn(1.0 / Math.tan(x));
        when(secStub.calculate(eq(x), anyDouble())).thenReturn(1.0 / Math.cos(x));
    }

    private void setupLogStubs(double x) {
        when(lnStub.calculate(eq(x), anyDouble())).thenReturn(Math.log(x));
        when(log3Stub.calculate(eq(x), anyDouble())).thenReturn(Math.log(x) / Math.log(3));
        when(log10Stub.calculate(eq(x), anyDouble())).thenReturn(Math.log10(x));
    }

    private double expectedTrig(double x) {
        return 1.0 / Math.tan(x) - 1.0 / Math.cos(x);
    }

    private double expectedLog(double x) {
        double lnVal = Math.log(x);
        double log10Val = Math.log10(x);
        double log3Val = Math.log(x) / Math.log(3);
        double inner = (lnVal - log10Val + lnVal / lnVal) / log3Val;
        double sq = inner * inner;
        return sq * sq;
    }

    @ParameterizedTest
    @CsvSource({"-0.5", "-1.0", "-2.0", "-3.0", "-4.0", "-5.0"})
    @DisplayName("system function for x <= 0 with all stubs")
    void testTrigPart(double x) {
        setupTrigStubs(x);
        SystemFunction system = new SystemFunction(cotStub, secStub, lnStub, log3Stub, log10Stub);
        double expected = expectedTrig(x);
        if (Double.isFinite(expected)) {
            assertEquals(expected, system.calculate(x, EPS), Math.abs(expected) * 1e-4 + 1e-6);
        }
    }

    @ParameterizedTest
    @CsvSource({"0.5", "2.0", "3.0", "4.0", "7.0"})
    @DisplayName("system function for x > 0 with all stubs")
    void testLogPart(double x) {
        setupLogStubs(x);
        SystemFunction system = new SystemFunction(cotStub, secStub, lnStub, log3Stub, log10Stub);
        double expected = expectedLog(x);
        if (Double.isFinite(expected)) {
            assertEquals(expected, system.calculate(x, EPS), Math.abs(expected) * 1e-4 + 1e-6);
        }
    }

    @ParameterizedTest
    @CsvSource({"1.0"})
    @DisplayName("x = 1 ln=0 => special case")
    void testLogAtOne(double x) {
        setupLogStubs(x);
        SystemFunction system = new SystemFunction(cotStub, secStub, lnStub, log3Stub, log10Stub);
        double result = system.calculate(x, EPS);
        assertTrue(Double.isNaN(result) || !Double.isFinite(result));
    }
}
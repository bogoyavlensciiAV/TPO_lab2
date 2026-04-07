package ru.tpo2.functions.trig;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import ru.tpo2.functions.MathFunction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class CotTest {

    private static final double EPS = 1e-6;

    @ParameterizedTest
    @CsvSource({
        "0.7853981633974483, 1.0",     // pi/4
        "-0.7853981633974483, -1.0",   // -pi/4
        "1.0, 0.6420926159",
        "-1.0, -0.6420926159",
        "0.5, 1.8304877217",
    })
    @DisplayName("cot at known values")
    void testKnownValues(double x, double expected) {
        MathFunction sinStub = Mockito.mock(MathFunction.class);
        MathFunction cosStub = Mockito.mock(MathFunction.class);
        when(sinStub.calculate(anyDouble(), eq(EPS))).thenAnswer(inv -> Math.sin((double) inv.getArgument(0)));
        when(cosStub.calculate(anyDouble(), eq(EPS))).thenAnswer(inv -> Math.cos((double) inv.getArgument(0)));
        Cot cot = new Cot(sinStub, cosStub);
        assertEquals(expected, cot.calculate(x, EPS), 1e-4);
    }

    @ParameterizedTest
    @CsvSource({
        "0.0",
        "3.141592653589793",   // pi
        "-3.141592653589793",  // -pi
    })
    @DisplayName("cot at multiples of pi is NaN")
    void testUndefined(double x) {
        MathFunction sinStub = Mockito.mock(MathFunction.class);
        MathFunction cosStub = Mockito.mock(MathFunction.class);
        when(sinStub.calculate(eq(x), eq(EPS))).thenReturn(0.0);
        when(cosStub.calculate(anyDouble(), eq(EPS))).thenAnswer(inv -> Math.cos((double) inv.getArgument(0)));
        Cot cot = new Cot(sinStub, cosStub);
        assertTrue(Double.isNaN(cot.calculate(x, EPS)));
    }
}

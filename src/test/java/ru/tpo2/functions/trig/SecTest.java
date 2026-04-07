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

class SecTest {

    private static final double EPS = 1e-6;

    @ParameterizedTest
    @CsvSource({
        "0.0, 1.0",
        "1.0, 1.8508157177",
        "-1.0, 1.8508157177",
        "3.141592653589793, -1.0",  // pi
    })
    @DisplayName("sec at known values")
    void testKnownValues(double x, double expected) {
        MathFunction cosStub = Mockito.mock(MathFunction.class);
        when(cosStub.calculate(anyDouble(), eq(EPS))).thenAnswer(inv -> Math.cos((double) inv.getArgument(0)));
        Sec sec = new Sec(cosStub);
        assertEquals(expected, sec.calculate(x, EPS), 1e-4);
    }

    @ParameterizedTest
    @CsvSource({"1.5707963267948966", "-1.5707963267948966"})
    @DisplayName("sec at ±pi/2 is NaN")
    void testUndefined(double x) {
        MathFunction cosStub = Mockito.mock(MathFunction.class);
        when(cosStub.calculate(eq(x), eq(EPS))).thenReturn(0.0);
        Sec sec = new Sec(cosStub);
        assertTrue(Double.isNaN(sec.calculate(x, EPS)));
    }
}

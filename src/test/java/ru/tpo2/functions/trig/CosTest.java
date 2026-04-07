package ru.tpo2.functions.trig;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import ru.tpo2.functions.MathFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class CosTest {

    private static final double EPS = 1e-6;

    @ParameterizedTest
    @CsvSource({
        "0.0, 1.0",
        "1.5707963267948966, 0.0",    // pi/2
        "3.141592653589793, -1.0",     // pi
        "-1.5707963267948966, 0.0",    // -pi/2
        "-3.141592653589793, -1.0",    // -pi
        "1.0, 0.5403023059",
        "-2.0, -0.4161468365",
    })
    @DisplayName("cos with sin stub")
    void testWithStub(double x, double expected) {
        MathFunction sinStub = Mockito.mock(MathFunction.class);
        when(sinStub.calculate(anyDouble(), eq(EPS))).thenAnswer(inv -> Math.sin((double) inv.getArgument(0)));

        Cos cos = new Cos(sinStub);
        assertEquals(expected, cos.calculate(x, EPS), 1e-4);
    }
}

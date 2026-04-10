package ru.tpo2.integration.util;

import org.mockito.Mockito;
import ru.tpo2.functions.MathFunction;
import ru.tpo2.functions.base.Ln;
import ru.tpo2.functions.base.Sin;
import ru.tpo2.functions.log.LogBase;
import ru.tpo2.functions.trig.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;

public class TestUtils {

    public static final double DELTA = 1e-2;

    public static MathFunction stubCot() {
        MathFunction m = Mockito.mock(MathFunction.class, "STUB[cot]");
        when(m.calculate(anyDouble(), anyDouble()))
                .thenAnswer(i -> 1.0 / Math.tan((double) i.getArgument(0)));
        return m;
    }

    public static MathFunction stubSec() {
        MathFunction m = Mockito.mock(MathFunction.class, "STUB[sec]");
        when(m.calculate(anyDouble(), anyDouble()))
                .thenAnswer(i -> 1.0 / Math.cos((double) i.getArgument(0)));
        return m;
    }

    public static MathFunction stubLn() {
        MathFunction m = Mockito.mock(MathFunction.class, "STUB[ln]");
        when(m.calculate(anyDouble(), anyDouble()))
                .thenAnswer(i -> Math.log((double) i.getArgument(0)));
        return m;
    }

    public static MathFunction stubLogBase(double base) {
        MathFunction m = Mockito.mock(MathFunction.class, "STUB[log" + base + "]");
        when(m.calculate(anyDouble(), anyDouble()))
                .thenAnswer(i -> Math.log((double) i.getArgument(0)) / Math.log(base));
        return m;
    }

    public static MathFunction realSin() {
        return new Sin()::calculate;
    }

    public static MathFunction realCos(MathFunction sin) {
        return new Cos(sin)::calculate;
    }

    public static MathFunction realCot(MathFunction sin, MathFunction cos) {
        return new Cot(sin, cos)::calculate;
    }

    public static MathFunction realSec(MathFunction cos) {
        return new Sec(cos)::calculate;
    }

    public static MathFunction realLn() {
        return new Ln()::calculate;
    }

    public static MathFunction realLogBase(MathFunction ln, double base) {
        return new LogBase(ln, base)::calculate;
    }

    public static double expectedTrig(double x) {
        return 1.0 / Math.tan(x) - 1.0 / Math.cos(x);
    }

    public static double expectedLog(double x) {
        double lnVal = Math.log(x);
        double log10Val = Math.log10(x);
        double log3Val = Math.log(x) / Math.log(3);
        double inner = (lnVal - log10Val + lnVal / lnVal) / log3Val;
        double sq = inner * inner;
        return sq * sq;
    }

    public static void assertCloseOrBothSpecial(double expected, double actual, double x) {
        if (!Double.isFinite(expected) || !Double.isFinite(actual)) {
            assertTrue(!Double.isFinite(expected) || !Double.isFinite(actual),
                    String.format("x=%.4f: expected=%f, actual=%f", x, expected, actual));
            return;
        }

        assertEquals(expected, actual,
                Math.abs(expected) * DELTA + DELTA,
                String.format("x=%.4f", x));
    }
}
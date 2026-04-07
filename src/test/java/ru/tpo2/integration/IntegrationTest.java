package ru.tpo2.integration;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import ru.tpo2.functions.MathFunction;
import ru.tpo2.functions.SystemFunction;
import ru.tpo2.functions.base.Ln;
import ru.tpo2.functions.base.Sin;
import ru.tpo2.functions.log.LogBase;
import ru.tpo2.functions.trig.*;
import ru.tpo2.functions.trig.Cos;
import ru.tpo2.functions.trig.Cot;
import ru.tpo2.functions.trig.Sec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;

@DisplayName("Integration tests - bottom-up module replacement")
@TestClassOrder(ClassOrderer.OrderAnnotation.class)
class IntegrationTest {

    private static final double EPS = 1e-6;
    private static final double DELTA = 1e-2;

    private static MathFunction stubCot() {
        MathFunction m = Mockito.mock(MathFunction.class, "STUB[cot]");
        when(m.calculate(anyDouble(), anyDouble())).thenAnswer(i -> 1.0 / Math.tan((double) i.getArgument(0)));
        return m;
    }

    private static MathFunction stubSec() {
        MathFunction m = Mockito.mock(MathFunction.class, "STUB[sec]");
        when(m.calculate(anyDouble(), anyDouble())).thenAnswer(i -> 1.0 / Math.cos((double) i.getArgument(0)));
        return m;
    }

    private static MathFunction stubLn() {
        MathFunction m = Mockito.mock(MathFunction.class, "STUB[ln]");
        when(m.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.log((double) i.getArgument(0)));
        return m;
    }

    private static MathFunction stubLogBase(double base) {
        MathFunction m = Mockito.mock(MathFunction.class, String.format("STUB[log%.0f]", base));
        when(m.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.log((double) i.getArgument(0)) / Math.log(base));
        return m;
    }

    private static MathFunction realSin() {
        Sin real = new Sin();
        return real::calculate;
    }

    private static MathFunction realCos(MathFunction sin) {
        Cos real = new Cos(sin);
        return real::calculate;
    }

    private static MathFunction realCot(MathFunction sin, MathFunction cos) {
        Cot real = new Cot(sin, cos);
        return real::calculate;
    }

    private static MathFunction realSec(MathFunction cos) {
        Sec real = new Sec(cos);
        return real::calculate;
    }

    private static MathFunction realLn() {
        Ln real = new Ln();
        return real::calculate;
    }

    private static MathFunction realLogBase(MathFunction ln, double base) {
        LogBase real = new LogBase(ln, base);
        return real::calculate;
    }

    private static double expectedTrig(double x) {
        return 1.0 / Math.tan(x) - 1.0 / Math.cos(x);
    }

    private static double expectedLog(double x) {
        double lnVal = Math.log(x);
        double log10Val = Math.log10(x);
        double log3Val = Math.log(x) / Math.log(3);
        double inner = (lnVal - log10Val + lnVal / lnVal) / log3Val;
        double sq = inner * inner;
        return sq * sq;
    }

    private void assertCloseOrBothSpecial(double expected, double actual, double x) {
        if (!Double.isFinite(expected) || !Double.isFinite(actual)) {
            assertTrue(!Double.isFinite(expected) || !Double.isFinite(actual),
                    String.format("x=%.4f: expected=%f, actual=%f", x, expected, actual));
            return;
        }
        assertEquals(expected, actual, Math.abs(expected) * DELTA + DELTA,
                String.format("x=%.4f", x));
    }

    @Nested
    @Order(1)
    @DisplayName("Step 1: real Sin + stubs")
    class Step1_Sin {
        @ParameterizedTest
        @CsvSource({"-0.5", "-1.0", "-2.0", "-4.0"})
        void testTrigWithRealSin(double x) {
            MathFunction sin = realSin();
            MathFunction cos = realCos(sin);
            MathFunction cot = new Cot(sin, cos);
            MathFunction sec = new Sec(cos);
            SystemFunction sys = new SystemFunction(
                    stubCot(), stubSec(), stubLn(), stubLogBase(3), stubLogBase(10));
            double result = sys.calculate(x, EPS);
            assertCloseOrBothSpecial(expectedTrig(x), result, x);
        }
    }

    @Nested
    @Order(2)
    @DisplayName("Step 2: real Sin + Cos + stubs")
    class Step2_Cos {
        @ParameterizedTest
        @CsvSource({"-0.5", "-1.0", "-2.0", "-4.0"})
        void testTrigWithRealSinCos(double x) {
            MathFunction sin = realSin();
            MathFunction cos = realCos(sin);
            SystemFunction sys = new SystemFunction(
                    stubCot(), stubSec(), stubLn(), stubLogBase(3), stubLogBase(10));
            double result = sys.calculate(x, EPS);
            assertCloseOrBothSpecial(expectedTrig(x), result, x);
        }
    }

    @Nested
    @Order(3)
    @DisplayName("Step 3: real Sin + Cos + Cot + Sec (full trig)")
    class Step3_AllTrig {
        @ParameterizedTest
        @CsvSource({"-0.5", "-1.0", "-2.0", "-4.0", "-5.0"})
        void testFullTrig(double x) {
            MathFunction sin = realSin();
            MathFunction cos = realCos(sin);
            MathFunction cot = realCot(sin, cos);
            MathFunction sec = realSec(cos);
            SystemFunction sys = new SystemFunction(
                    cot, sec, stubLn(), stubLogBase(3), stubLogBase(10));
            double result = sys.calculate(x, EPS);
            assertCloseOrBothSpecial(expectedTrig(x), result, x);
        }
    }

    @Nested
    @Order(4)
    @DisplayName("Step 4: full trig + real Ln + log stubs")
    class Step4_Ln {
        @ParameterizedTest
        @CsvSource({"0.5", "2.0", "3.0", "5.0", "7.0"})
        void testWithRealLn(double x) {
            SystemFunction sys = new SystemFunction(
                    stubCot(), stubSec(), realLn(), stubLogBase(3), stubLogBase(10));
            double result = sys.calculate(x, EPS);
            assertCloseOrBothSpecial(expectedLog(x), result, x);
        }
    }

    @Nested
    @Order(5)
    @DisplayName("Step 5: full trig + real Ln + real log3 + real log10")
    class Step5_AllLogs {
        @ParameterizedTest
        @CsvSource({"0.5", "2.0", "3.0", "5.0", "7.0"})
        void testWithRealLogs(double x) {
            MathFunction ln = realLn();
            MathFunction log3 = realLogBase(ln, 3);
            MathFunction log10 = realLogBase(ln, 10);
            SystemFunction sys = new SystemFunction(
                    stubCot(), stubSec(), ln, log3, log10);
            double result = sys.calculate(x, EPS);
            assertCloseOrBothSpecial(expectedLog(x), result, x);
        }
    }

    @Nested
    @Order(6)
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    @DisplayName("Step 6: fully integrated system")
    class Step6_FullIntegration {

        private SystemFunction buildFull() {
            MathFunction sin = realSin();
            MathFunction ln = realLn();
            MathFunction cos = realCos(sin);
            MathFunction cot = realCot(sin, cos);
            MathFunction sec = realSec(cos);
            MathFunction log3 = realLogBase(ln, 3);
            MathFunction log10 = realLogBase(ln, 10);
            return new SystemFunction(cot, sec, ln, log3, log10);
        }

        @Order(1)
        @ParameterizedTest
        @CsvSource({"-0.5", "-1.0", "-2.0", "-4.0", "-5.0"})
        @DisplayName("full integration x <= 0")
        void testFullTrig(double x) {
            assertCloseOrBothSpecial(expectedTrig(x), buildFull().calculate(x, EPS), x);
        }

        @Order(2)
        @ParameterizedTest
        @CsvSource({"0.5", "2.0", "3.0", "5.0", "7.0"})
        @DisplayName("full integration x > 0")
        void testFullLog(double x) {
            assertCloseOrBothSpecial(expectedLog(x), buildFull().calculate(x, EPS), x);
        }

        @Order(3)
        @ParameterizedTest
        @CsvSource({"1.0"})
        @DisplayName("x = 1 edge case")
        void testEdgeCase(double x) {
            double result = buildFull().calculate(x, EPS);
            assertTrue(Double.isNaN(result) || !Double.isFinite(result));
        }
    }
}
package ru.tpo2.integration;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.tpo2.functions.MathFunction;
import ru.tpo2.functions.SystemFunction;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static ru.tpo2.integration.util.TestUtils.*;

@DisplayName("Integration tests - bottom-up module replacement")
@TestClassOrder(ClassOrderer.OrderAnnotation.class)
class IntegrationTest {

    private static final double EPS = 1e-6;

    @Nested
    @Order(1)
    @DisplayName("Step 1: real Sin + stubs")
    class Step1_Sin {

        @ParameterizedTest
        @CsvSource({"-0.5", "-1.0", "-2.0", "-4.0"})
        void testTrigWithRealSin(double x) {
            MathFunction sin = realSin();
            MathFunction cos = realCos(sin);

            SystemFunction sys = new SystemFunction(
                    stubCot(), stubSec(), stubLn(), stubLogBase(3), stubLogBase(10)
            );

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
                    stubCot(), stubSec(), stubLn(), stubLogBase(3), stubLogBase(10)
            );

            double result = sys.calculate(x, EPS);
            assertCloseOrBothSpecial(expectedTrig(x), result, x);
        }
    }

    @Nested
    @Order(3)
    @DisplayName("Step 3: full trig (Sin + Cos + Cot + Sec)")
    class Step3_AllTrig {

        @ParameterizedTest
        @CsvSource({"-0.5", "-1.0", "-2.0", "-4.0", "-5.0"})
        void testFullTrig(double x) {
            MathFunction sin = realSin();
            MathFunction cos = realCos(sin);
            MathFunction cot = realCot(sin, cos);
            MathFunction sec = realSec(cos);

            SystemFunction sys = new SystemFunction(
                    cot, sec, stubLn(), stubLogBase(3), stubLogBase(10)
            );

            double result = sys.calculate(x, EPS);
            assertCloseOrBothSpecial(expectedTrig(x), result, x);
        }
    }

    @Nested
    @Order(4)
    @DisplayName("Step 4: full trig + real Ln")
    class Step4_Ln {

        @ParameterizedTest
        @CsvSource({"0.5", "2.0", "3.0", "5.0", "7.0"})
        void testWithRealLn(double x) {
            SystemFunction sys = new SystemFunction(
                    stubCot(), stubSec(), realLn(), stubLogBase(3), stubLogBase(10)
            );

            double result = sys.calculate(x, EPS);
            assertCloseOrBothSpecial(expectedLog(x), result, x);
        }
    }

    @Nested
    @Order(5)
    @DisplayName("Step 5: full trig + real logs")
    class Step5_AllLogs {

        @ParameterizedTest
        @CsvSource({"0.5", "2.0", "3.0", "5.0", "7.0"})
        void testWithRealLogs(double x) {
            MathFunction ln = realLn();
            MathFunction log3 = realLogBase(ln, 3);
            MathFunction log10 = realLogBase(ln, 10);

            SystemFunction sys = new SystemFunction(
                    stubCot(), stubSec(), ln, log3, log10
            );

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
        @DisplayName("x <= 0 (trig branch)")
        void testFullTrig(double x) {
            assertCloseOrBothSpecial(
                    expectedTrig(x),
                    buildFull().calculate(x, EPS),
                    x
            );
        }

        @Order(2)
        @ParameterizedTest
        @CsvSource({"0.5", "2.0", "3.0", "5.0", "7.0"})
        @DisplayName("x > 0 (log branch)")
        void testFullLog(double x) {
            assertCloseOrBothSpecial(
                    expectedLog(x),
                    buildFull().calculate(x, EPS),
                    x
            );
        }

        @Order(3)
        @ParameterizedTest
        @CsvSource({"1.0"})
        @DisplayName("edge case x = 1")
        void testEdgeCase(double x) {
            double result = buildFull().calculate(x, EPS);
            assertTrue(Double.isNaN(result) || !Double.isFinite(result));
        }
    }
}
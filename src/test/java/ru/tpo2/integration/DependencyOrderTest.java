package ru.tpo2.integration;

import org.junit.jupiter.api.*;
import org.mockito.InOrder;
import ru.tpo2.functions.MathFunction;
import ru.tpo2.functions.SystemFunction;
import ru.tpo2.functions.trig.*;
import ru.tpo2.functions.log.LogBase;
import ru.tpo2.functions.trig.Cos;
import ru.tpo2.functions.trig.Cot;
import ru.tpo2.functions.trig.Sec;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("Dependency order verification (module call graph)")
@TestClassOrder(ClassOrderer.OrderAnnotation.class)
class DependencyOrderTest {

    @Nested
    @Order(1)
    @DisplayName("SystemFunction calls trig modules in correct order (x <= 0)")
    class TrigCallOrder {

        private MathFunction cotMock, secMock;
        private MathFunction lnMock, log3Mock, log10Mock;
        private SystemFunction system;

        @BeforeEach
        void setUp() {
            cotMock = mock(MathFunction.class, "cot");
            secMock = mock(MathFunction.class, "sec");
            lnMock = mock(MathFunction.class, "ln");
            log3Mock = mock(MathFunction.class, "log3");
            log10Mock = mock(MathFunction.class, "log10");

            when(cotMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> 1.0 / Math.tan((double) i.getArgument(0)));
            when(secMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> 1.0 / Math.cos((double) i.getArgument(0)));

            system = new SystemFunction(cotMock, secMock, lnMock, log3Mock, log10Mock);
        }

        @Test
        @DisplayName("SystemFunction -> cot, sec")
        void testSystemCallsTrigModules() {
            double x = -1.0;
            system.calculate(x, 1e-6);

            InOrder inOrder = inOrder(cotMock, secMock);
            inOrder.verify(cotMock).calculate(eq(x), anyDouble());
            inOrder.verify(secMock).calculate(eq(x), anyDouble());

            verifyNoInteractions(lnMock, log3Mock, log10Mock);
        }

        @Test
        @DisplayName("no log modules called for x <= 0")
        void testNoLogCallsForNegative() {
            system.calculate(-2.0, 1e-6);
            verifyNoInteractions(lnMock, log3Mock, log10Mock);
        }
    }

    @Nested
    @Order(2)
    @DisplayName("SystemFunction calls log modules in correct order (x > 0)")
    class LogCallOrder {

        private MathFunction cotMock, secMock;
        private MathFunction lnMock, log3Mock, log10Mock;
        private SystemFunction system;

        @BeforeEach
        void setUp() {
            cotMock = mock(MathFunction.class, "cot");
            secMock = mock(MathFunction.class, "sec");
            lnMock = mock(MathFunction.class, "ln");
            log3Mock = mock(MathFunction.class, "log3");
            log10Mock = mock(MathFunction.class, "log10");

            when(lnMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.log((double) i.getArgument(0)));
            when(log3Mock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.log((double) i.getArgument(0)) / Math.log(3));
            when(log10Mock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.log10((double) i.getArgument(0)));

            system = new SystemFunction(cotMock, secMock, lnMock, log3Mock, log10Mock);
        }

        @Test
        @DisplayName("SystemFunction -> ln, log10, log3")
        void testSystemCallsLogModules() {
            double x = 3.0;
            system.calculate(x, 1e-6);

            verify(lnMock).calculate(eq(x), anyDouble());
            verify(log10Mock).calculate(eq(x), anyDouble());
            verify(log3Mock).calculate(eq(x), anyDouble());

            verifyNoInteractions(cotMock, secMock);
        }

        @Test
        @DisplayName("no trig modules called for x > 0")
        void testNoTrigCallsForPositive() {
            system.calculate(5.0, 1e-6);
            verifyNoInteractions(cotMock, secMock);
        }
    }

    @Nested
    @Order(3)
    @DisplayName("Cos depends on Sin (cos -> sin)")
    class CosCallsSin {
        @Test
        @DisplayName("Cos.calculate triggers Sin.calculate")
        void testCosDependsOnSin() {
            MathFunction sinMock = mock(MathFunction.class, "sin");
            when(sinMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.sin((double) i.getArgument(0)));
            Cos cos = new Cos(sinMock);
            cos.calculate(-1.0, 1e-6);
            verify(sinMock).calculate(eq(Math.PI / 2 - (-1.0)), anyDouble());
        }
    }

    @Nested
    @Order(4)
    @DisplayName("Cot depends on Sin and Cos (cot -> sin, cos)")
    class CotCallsSinCos {
        @Test
        @DisplayName("Cot.calculate triggers Sin then Cos")
        void testCotDependsOnSinCos() {
            MathFunction sinMock = mock(MathFunction.class, "sin");
            MathFunction cosMock = mock(MathFunction.class, "cos");
            when(sinMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.sin((double) i.getArgument(0)));
            when(cosMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.cos((double) i.getArgument(0)));
            Cot cot = new Cot(sinMock, cosMock);
            cot.calculate(-1.0, 1e-6);
            InOrder inOrder = inOrder(sinMock, cosMock);
            inOrder.verify(sinMock).calculate(eq(-1.0), anyDouble());
            inOrder.verify(cosMock).calculate(eq(-1.0), anyDouble());
        }
    }

    @Nested
    @Order(5)
    @DisplayName("Sec depends on Cos (sec -> cos)")
    class SecCallsCos {
        @Test
        @DisplayName("Sec.calculate triggers Cos.calculate")
        void testSecDependsOnCos() {
            MathFunction cosMock = mock(MathFunction.class, "cos");
            when(cosMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.cos((double) i.getArgument(0)));
            Sec sec = new Sec(cosMock);
            sec.calculate(-1.0, 1e-6);
            verify(cosMock).calculate(eq(-1.0), anyDouble());
        }
    }

    @Nested
    @Order(6)
    @DisplayName("LogBase depends on Ln (log_b -> ln)")
    class LogCallsLn {
        @Test
        @DisplayName("LogBase.calculate triggers Ln.calculate for x and base")
        void testLogDependsOnLn() {
            MathFunction lnMock = mock(MathFunction.class, "ln");
            when(lnMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.log((double) i.getArgument(0)));
            LogBase log5 = new LogBase(lnMock, 5);
            log5.calculate(3.0, 1e-6);
            InOrder inOrder = inOrder(lnMock);
            inOrder.verify(lnMock).calculate(eq(3.0), anyDouble());
            inOrder.verify(lnMock).calculate(eq(5.0), anyDouble());
        }
    }

    @Nested
    @Order(7)
    @DisplayName("Full dependency chain: SystemFunction -> cot/sec -> cos -> sin")
    class FullTrigChain {
        @Test
        @DisplayName("Full chain: system -> cot/sec -> cos -> sin")
        void testFullTrigDependencyChain() {
            MathFunction sinMock = mock(MathFunction.class, "sin");
            when(sinMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.sin((double) i.getArgument(0)));

            Cos cos = new Cos(sinMock);
            Cot cot = new Cot(sinMock, cos);
            Sec sec = new Sec(cos);

            MathFunction lnMock = mock(MathFunction.class);
            MathFunction log3Mock = mock(MathFunction.class);
            MathFunction log10Mock = mock(MathFunction.class);

            SystemFunction system = new SystemFunction(cot, sec, lnMock, log3Mock, log10Mock);
            system.calculate(-1.0, 1e-6);

            verify(sinMock, atLeast(1)).calculate(eq(-1.0), anyDouble());
            verifyNoInteractions(lnMock, log3Mock, log10Mock);
        }
    }

    @Nested
    @Order(8)
    @DisplayName("Full dependency chain: SystemFunction -> log_b -> ln")
    class FullLogChain {
        @Test
        @DisplayName("Full chain: system -> ln, log3, log10 -> ln")
        void testFullLogDependencyChain() {
            MathFunction lnMock = mock(MathFunction.class, "ln");
            when(lnMock.calculate(anyDouble(), anyDouble())).thenAnswer(i -> Math.log((double) i.getArgument(0)));

            LogBase log3 = new LogBase(lnMock, 3);
            LogBase log10 = new LogBase(lnMock, 10);

            MathFunction cotMock = mock(MathFunction.class);
            MathFunction secMock = mock(MathFunction.class);

            SystemFunction system = new SystemFunction(cotMock, secMock, lnMock, log3, log10);
            system.calculate(3.0, 1e-6);

            verify(lnMock, atLeast(1)).calculate(eq(3.0), anyDouble());
            verify(lnMock, atLeast(1)).calculate(eq(10.0), anyDouble());
            verifyNoInteractions(cotMock, secMock);
        }
    }
}
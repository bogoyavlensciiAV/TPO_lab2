package ru.tpo2.functions;

public class SystemFunction implements MathFunction {

    private final MathFunction cot;
    private final MathFunction sec;
    private final MathFunction ln;
    private final MathFunction log3;
    private final MathFunction log10;

    public SystemFunction(MathFunction cot, MathFunction sec,
                          MathFunction ln, MathFunction log3, MathFunction log10) {
        this.cot = cot;
        this.sec = sec;
        this.ln = ln;
        this.log3 = log3;
        this.log10 = log10;
    }

    @Override
    public double calculate(double x, double eps) {
        if (x <= 0) {
            return calculateTrig(x, eps);
        } else {
            return calculateLog(x, eps);
        }
    }

    private double calculateTrig(double x, double eps) {
        double cotVal = cot.calculate(x, eps);
        double secVal = sec.calculate(x, eps);
        return cotVal - secVal;
    }

    private double calculateLog(double x, double eps) {
        double lnVal = ln.calculate(x, eps);
        double log10Val = log10.calculate(x, eps);
        double log3Val = log3.calculate(x, eps);

        if (Math.abs(log3Val) < eps) return Double.NaN;
        if (Math.abs(lnVal) < eps) return Double.NaN;

        double lnDivLn = lnVal / lnVal;
        double inner = (lnVal - log10Val + lnDivLn) / log3Val;
        double squared = inner * inner;
        return squared * squared;
    }
}
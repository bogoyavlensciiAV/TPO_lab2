package ru.tpo2.functions.log;

import ru.tpo2.functions.MathFunction;

public class LogBase implements MathFunction {

    private final MathFunction ln;
    private final double base;

    public LogBase(MathFunction ln, double base) {
        if (base <= 0 || base == 1) throw new IllegalArgumentException("Invalid log base: " + base);
        this.ln = ln;
        this.base = base;
    }

    @Override
    public double calculate(double x, double eps) {
        if (x <= 0) return Double.NaN;
        double lnX = ln.calculate(x, eps);
        double lnBase = ln.calculate(base, eps);
        if (Math.abs(lnBase) < eps) return Double.NaN;
        return lnX / lnBase;
    }
}

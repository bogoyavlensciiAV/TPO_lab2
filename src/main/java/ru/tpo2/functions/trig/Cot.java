package ru.tpo2.functions.trig;

import ru.tpo2.functions.MathFunction;

public class Cot implements MathFunction {

    private final MathFunction sin;
    private final MathFunction cos;

    public Cot(MathFunction sin, MathFunction cos) {
        this.sin = sin;
        this.cos = cos;
    }

    @Override
    public double calculate(double x, double eps) {
        double sinVal = sin.calculate(x, eps);
        if (Math.abs(sinVal) < eps) return Double.NaN;
        return cos.calculate(x, eps) / sinVal;
    }
}

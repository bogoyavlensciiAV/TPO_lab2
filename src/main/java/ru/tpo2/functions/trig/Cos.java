package ru.tpo2.functions.trig;

import ru.tpo2.functions.MathFunction;

public class Cos implements MathFunction {

    private final MathFunction sin;

    public Cos(MathFunction sin) {
        this.sin = sin;
    }

    @Override
    public double calculate(double x, double eps) {
        return sin.calculate(Math.PI / 2 - x, eps);
    }
}

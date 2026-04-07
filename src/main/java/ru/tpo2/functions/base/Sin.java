package ru.tpo2.functions.base;

import ru.tpo2.functions.MathFunction;

public class Sin implements MathFunction {

    @Override
    public double calculate(double x, double eps) {
        x = normalizeAngle(x);
        double term = x;
        double sum = term;
        for (int n = 1; Math.abs(term) > eps; n++) {
            term *= -x * x / ((2.0 * n) * (2.0 * n + 1));
            sum += term;
        }
        return sum;
    }

    private double normalizeAngle(double x) {
        x = x % (2 * Math.PI);
        if (x > Math.PI) x -= 2 * Math.PI;
        if (x < -Math.PI) x += 2 * Math.PI;
        return x;
    }
}

package ru.tpo2.functions.base;

import ru.tpo2.functions.MathFunction;

public class Ln implements MathFunction {

    @Override
    public double calculate(double x, double eps) {
        if (x <= 0) return Double.NaN;
        if (Double.isInfinite(x)) return Double.POSITIVE_INFINITY;
        if (x == 1.0) return 0.0;

        double t = (x - 1) / (x + 1);
        double t2 = t * t;
        double term = t;
        double sum = term;
        for (int n = 1; Math.abs(term) > eps / 2; n++) {
            term *= t2;
            sum += term / (2.0 * n + 1);
        }
        return 2.0 * sum;
    }
}

package ru.tpo2.util;

import ru.tpo2.functions.MathFunction;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class CsvWriter {

    private final String separator;

    public CsvWriter() {
        this(",");
    }

    public CsvWriter(String separator) {
        this.separator = separator;
    }

    public void write(String filename, MathFunction function, double from, double to, double step, double eps) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("x" + separator + "f(x)");
            for (double x = from; x <= to + step / 2; x += step) {
                double result = function.calculate(x, eps);
                pw.printf("%.6f%s%.10f%n", x, separator, result);
            }
        }
    }
}

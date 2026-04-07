package ru.tpo2;

import ru.tpo2.functions.SystemFunction;
import ru.tpo2.functions.base.Ln;
import ru.tpo2.functions.base.Sin;
import ru.tpo2.functions.log.LogBase;
import ru.tpo2.functions.trig.*;
import ru.tpo2.functions.trig.Cos;
import ru.tpo2.functions.trig.Cot;
import ru.tpo2.functions.trig.Sec;
import ru.tpo2.util.CsvWriter;

import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {
        double eps = 1e-8;
        new java.io.File("csv").mkdirs();
        CsvWriter writer = new CsvWriter(",");

        Sin sin = new Sin();
        Ln ln = new Ln();
        Cos cos = new Cos(sin);
        Cot cot = new Cot(sin, cos);
        Sec sec = new Sec(cos);
        LogBase log3 = new LogBase(ln, 3);
        LogBase log10 = new LogBase(ln, 10);

        SystemFunction system = new SystemFunction(cot, sec, ln, log3, log10);

        writer.write("csv/sin.csv", sin, -4 * Math.PI, 0, 0.1, eps);
        writer.write("csv/cos.csv", cos, -4 * Math.PI, 0, 0.1, eps);
        writer.write("csv/cot.csv", cot, -4 * Math.PI, 0, 0.1, eps);
        writer.write("csv/sec.csv", sec, -4 * Math.PI, 0, 0.1, eps);
        writer.write("csv/ln.csv", ln, 0.1, 10, 0.1, eps);
        writer.write("csv/log3.csv", log3, 0.1, 10, 0.1, eps);
        writer.write("csv/log10.csv", log10, 0.1, 10, 0.1, eps);
        writer.write("csv/system_neg.csv", system, -4 * Math.PI, -0.1, 0.1, eps);
        writer.write("csv/system_pos.csv", system, 0.1, 10, 0.1, eps);

        System.out.println("CSV files generated in csv/ directory");
    }
}
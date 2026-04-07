package ru.tpo2;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void testMain() throws IOException {
        Main.main(new String[]{});
        assertTrue(new File("csv/sin.csv").exists());
        assertTrue(new File("csv/system_neg.csv").exists());
        assertTrue(new File("csv/system_pos.csv").exists());
    }

    @AfterAll
    static void cleanup() {
        File csvDir = new File("csv");
        if (csvDir.exists()) {
            for (File f : Objects.requireNonNull(csvDir.listFiles())) f.delete();
            csvDir.delete();
        }
    }

    @Test
    void testConstructor() {
        new Main();
    }
}
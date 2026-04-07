package ru.tpo2.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvWriterTest {

    @Test
    void testWriteWithSeparator(@TempDir Path tempDir) throws IOException {
        String file = tempDir.resolve("test.csv").toString();
        CsvWriter writer = new CsvWriter(",");
        writer.write(file, (x, eps) -> x * 2, 0, 1, 0.5, 1e-6);

        List<String> lines = Files.readAllLines(Path.of(file));
        assertEquals("x,f(x)", lines.get(0));
        assertEquals(4, lines.size());
    }

    @Test
    void testWriteDefaultSeparator(@TempDir Path tempDir) throws IOException {
        String file = tempDir.resolve("test2.csv").toString();
        CsvWriter writer = new CsvWriter();
        writer.write(file, (x, eps) -> x, 0, 0.5, 0.5, 1e-6);

        List<String> lines = Files.readAllLines(Path.of(file));
        assertEquals("x,f(x)", lines.get(0));
        assertTrue(lines.get(1).contains(","));
    }
}
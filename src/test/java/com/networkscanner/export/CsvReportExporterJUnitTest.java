
package com.networkscanner.export;

import com.networkscanner.model.ScanResult;
import com.networkscanner.model.ScanStatus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvReportExporterJUnitTest {

    @TempDir
    Path tempDir;

    private final CsvReportExporter exporter = new CsvReportExporter();

    @Test
    void shouldCreateCsvFile() throws IOException {

        Path file = tempDir.resolve("reports/scan.csv");

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 80, ScanStatus.OPEN, 1500000, "HTTP")
        );

        exporter.export(results, file);

        assertTrue(Files.exists(file));
    }

    @Test
    void shouldWriteCsvHeader() throws IOException {

        Path file = tempDir.resolve("header.csv");

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 80, ScanStatus.OPEN, 1000000, "HTTP")
        );

        exporter.export(results, file);

        String content = Files.readString(file);

        assertTrue(content.startsWith(
                "Host,Port,Status,Service,Duration_Nanos,Duration_Millis"
        ));
    }

    @Test
    void shouldExportScanResultValues() throws IOException {

        Path file = tempDir.resolve("values.csv");

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 443, ScanStatus.OPEN, 2000000, "HTTPS")
        );

        exporter.export(results, file);

        String content = Files.readString(file);

        assertTrue(content.contains("127.0.0.1,443,OPEN,HTTPS,2000000,2.0"));
    }

    @Test
    void shouldExportMultipleResults() throws IOException {

        Path file = tempDir.resolve("multiple.csv");

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 80, ScanStatus.OPEN, 1000000, "HTTP"),
                new ScanResult("127.0.0.1", 22, ScanStatus.CLOSED, 2000000, "SSH")
        );

        exporter.export(results, file);

        List<String> lines = Files.readAllLines(file);

        assertEquals(3, lines.size());
        assertTrue(lines.get(1).contains("80,OPEN"));
        assertTrue(lines.get(2).contains("22,CLOSED"));
    }

    @Test
    void shouldEscapeCommasAndQuotes() throws IOException {

        Path file = tempDir.resolve("escaped.csv");

        List<ScanResult> results = List.of(
                new ScanResult("host,one", 80, ScanStatus.OPEN, 1000000, "Web \"Server\"")
        );

        exporter.export(results, file);

        String content = Files.readString(file);

        assertTrue(content.contains("\"host,one\""));
        assertTrue(content.contains("\"Web \"\"Server\"\"\""));
    }

    @Test
    void shouldRejectNullResults() {

        Path file = tempDir.resolve("null.csv");

        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.export(null, file)
        );
    }

    @Test
    void shouldRejectEmptyResults() {

        Path file = tempDir.resolve("empty.csv");

        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.export(List.of(), file)
        );
    }

    @Test
    void shouldRejectNullFilePath() {

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 80, ScanStatus.OPEN, 1000000, "HTTP")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.export(results, null)
        );
    }
}

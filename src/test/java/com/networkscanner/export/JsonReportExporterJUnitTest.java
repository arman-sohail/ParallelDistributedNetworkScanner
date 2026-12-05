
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

class JsonReportExporterJUnitTest {

    @TempDir
    Path tempDir;

    private final JsonReportExporter exporter = new JsonReportExporter();

    @Test
    void shouldCreateJsonFile() throws IOException {

        Path file = tempDir.resolve("reports/scan.json");

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 80, ScanStatus.OPEN, 1500000, "HTTP")
        );

        exporter.export(results, file);

        assertTrue(Files.exists(file));
    }

    @Test
    void shouldWriteValidJsonStructure() throws IOException {

        Path file = tempDir.resolve("structure.json");

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 80, ScanStatus.OPEN, 1000000, "HTTP")
        );

        exporter.export(results, file);

        String content = Files.readString(file);

        assertTrue(content.trim().startsWith("["));
        assertTrue(content.trim().endsWith("]"));
        assertTrue(content.contains("{"));
        assertTrue(content.contains("}"));
    }

    @Test
    void shouldExportAllScanResultFields() throws IOException {

        Path file = tempDir.resolve("fields.json");

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 443, ScanStatus.OPEN, 2000000, "HTTPS")
        );

        exporter.export(results, file);

        String content = Files.readString(file);

        assertTrue(content.contains("\"host\": \"127.0.0.1\""));
        assertTrue(content.contains("\"port\": 443"));
        assertTrue(content.contains("\"status\": \"OPEN\""));
        assertTrue(content.contains("\"serviceName\": \"HTTPS\""));
        assertTrue(content.contains("\"durationNanos\": 2000000"));
        assertTrue(content.contains("\"durationMillis\": 2.0"));
    }

    @Test
    void shouldExportMultipleResults() throws IOException {

        Path file = tempDir.resolve("multiple.json");

        List<ScanResult> results = List.of(
                new ScanResult("127.0.0.1", 80, ScanStatus.OPEN, 1000000, "HTTP"),
                new ScanResult("127.0.0.1", 22, ScanStatus.CLOSED, 2000000, "SSH")
        );

        exporter.export(results, file);

        String content = Files.readString(file);

        assertTrue(content.contains("\"port\": 80"));
        assertTrue(content.contains("\"port\": 22"));
        assertTrue(content.contains("\"status\": \"OPEN\""));
        assertTrue(content.contains("\"status\": \"CLOSED\""));
    }

    @Test
    void shouldEscapeQuotesAndBackslashes() throws IOException {

        Path file = tempDir.resolve("escaped.json");

        List<ScanResult> results = List.of(
                new ScanResult("host\"one\\test", 80, ScanStatus.OPEN, 1000000, "Web \"Server\"")
        );

        exporter.export(results, file);

        String content = Files.readString(file);

        assertTrue(content.contains("host\\\"one\\\\test"));
        assertTrue(content.contains("Web \\\"Server\\\""));
    }

    @Test
    void shouldEscapeControlCharacters() throws IOException {

        Path file = tempDir.resolve("control.json");

        List<ScanResult> results = List.of(
                new ScanResult("host\none", 80, ScanStatus.OPEN, 1000000, "HTTP\tServer")
        );

        exporter.export(results, file);

        String content = Files.readString(file);

        assertTrue(content.contains("host\\none"));
        assertTrue(content.contains("HTTP\\tServer"));
    }

    @Test
    void shouldRejectNullResults() {

        Path file = tempDir.resolve("null.json");

        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.export(null, file)
        );
    }

    @Test
    void shouldRejectEmptyResults() {

        Path file = tempDir.resolve("empty.json");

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

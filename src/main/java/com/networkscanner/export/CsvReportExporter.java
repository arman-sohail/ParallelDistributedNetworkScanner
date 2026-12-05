
package com.networkscanner.export;

import com.networkscanner.model.ScanResult;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvReportExporter {

    public void export(List<ScanResult> results, Path filePath) throws IOException {

        if (results == null || results.isEmpty()) {
            throw new IllegalArgumentException("Scan results cannot be null or empty.");
        }

        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null.");
        }

        Path parent = filePath.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardCharsets.UTF_8)) {

            writer.write("Host,Port,Status,Service,Duration_Nanos,Duration_Millis");
            writer.newLine();

            for (ScanResult result : results) {

                if (result == null) {
                    continue;
                }

                writer.write(escapeCsv(result.getTargetHost()));
                writer.write(",");
                writer.write(String.valueOf(result.getPort()));
                writer.write(",");
                writer.write(escapeCsv(String.valueOf(result.getStatus())));
                writer.write(",");
                writer.write(escapeCsv(result.getServiceName()));
                writer.write(",");
                writer.write(String.valueOf(result.getDurationNanos()));
                writer.write(",");
                writer.write(String.valueOf(result.getDurationMillis()));
                writer.newLine();
            }
        }
    }

    private String escapeCsv(String value) {

        if (value == null) {
            return "";
        }

        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {

            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}


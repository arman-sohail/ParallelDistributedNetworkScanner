
package com.networkscanner.export;

import com.networkscanner.model.ScanResult;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JsonReportExporter {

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

            writer.write("[");
            writer.newLine();

            boolean first = true;

            for (ScanResult result : results) {

                if (result == null) {
                    continue;
                }

                if (!first) {
                    writer.write(",");
                    writer.newLine();
                }

                writer.write("  {");
                writer.newLine();

                writer.write("    \"host\": \"" + escapeJson(result.getTargetHost()) + "\",");
                writer.newLine();

                writer.write("    \"port\": " + result.getPort() + ",");
                writer.newLine();

                writer.write("    \"status\": \"" + escapeJson(
                        String.valueOf(result.getStatus())) + "\",");
                writer.newLine();

                writer.write("    \"serviceName\": \"" + escapeJson(
                        result.getServiceName()) + "\",");
                writer.newLine();

                writer.write("    \"durationNanos\": " + result.getDurationNanos() + ",");
                writer.newLine();

                writer.write("    \"durationMillis\": " + result.getDurationMillis());
                writer.newLine();

                writer.write("  }");

                first = false;
            }

            writer.newLine();
            writer.write("]");
        }
    }

    private String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        StringBuilder escaped = new StringBuilder();

        for (char character : value.toCharArray()) {

            switch (character) {

                case '"':
                    escaped.append("\\\"");
                    break;

                case '\\':
                    escaped.append("\\\\");
                    break;

                case '\b':
                    escaped.append("\\b");
                    break;

                case '\f':
                    escaped.append("\\f");
                    break;

                case '\n':
                    escaped.append("\\n");
                    break;

                case '\r':
                    escaped.append("\\r");
                    break;

                case '\t':
                    escaped.append("\\t");
                    break;

                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }

        return escaped.toString();
    }
}

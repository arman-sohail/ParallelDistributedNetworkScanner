
package com.networkscanner.visualization;

import com.networkscanner.model.BenchmarkResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PerformanceChartJUnitTest {

    @TempDir
    Path temporaryDirectory;

    private static final List<BenchmarkResult> RESULTS = List.of(
            new BenchmarkResult(
                    "Sequential", 1453000, 4, 2, 2, 1, 1.0, 100.0
            ),
            new BenchmarkResult(
                    "Parallel", 943000, 4, 2, 2, 4, 1.54, 38.51
            ),
            new BenchmarkResult(
                    "Distributed", 36362000, 4, 2, 2, 2, 0.04, 2.00
            )
    );

    private final PerformanceChart chart = new PerformanceChart();

    @AfterEach
    void cleanGeneratedCharts() throws IOException {

        Path outputDirectory = Path.of("output");

        if (Files.exists(outputDirectory)) {

            Files.deleteIfExists(
                    outputDirectory.resolve("execution_time_chart.png")
            );

            Files.deleteIfExists(
                    outputDirectory.resolve("speedup_chart.png")
            );

            Files.deleteIfExists(
                    outputDirectory.resolve("efficiency_chart.png")
            );
        }
    }

    @Test
    void shouldGenerateExecutionTimeChart() throws IOException {

        chart.generateExecutionTimeChart(RESULTS);

        verifyChart("output/execution_time_chart.png");
    }

    @Test
    void shouldGenerateSpeedupChart() throws IOException {

        chart.generateSpeedupChart(RESULTS);

        verifyChart("output/speedup_chart.png");
    }

    @Test
    void shouldGenerateEfficiencyChart() throws IOException {

        chart.generateEfficiencyChart(RESULTS);

        verifyChart("output/efficiency_chart.png");
    }

    @Test
    void shouldGenerateAllThreeCharts() throws IOException {

        chart.generateExecutionTimeChart(RESULTS);
        chart.generateSpeedupChart(RESULTS);
        chart.generateEfficiencyChart(RESULTS);

        verifyChart("output/execution_time_chart.png");
        verifyChart("output/speedup_chart.png");
        verifyChart("output/efficiency_chart.png");
    }

    @Test
    void shouldRejectNullResults() {

        assertThrows(
                IllegalArgumentException.class,
                () -> chart.generateExecutionTimeChart(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> chart.generateSpeedupChart(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> chart.generateEfficiencyChart(null)
        );
    }

    @Test
    void shouldRejectEmptyResults() {

        List<BenchmarkResult> emptyResults = List.of();

        assertThrows(
                IllegalArgumentException.class,
                () -> chart.generateExecutionTimeChart(emptyResults)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> chart.generateSpeedupChart(emptyResults)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> chart.generateEfficiencyChart(emptyResults)
        );
    }

    private void verifyChart(String path) throws IOException {

        File file = new File(path);

        assertTrue(file.exists());
        assertTrue(file.length() > 0);

        byte[] signature = Files.readAllBytes(file.toPath());

        assertTrue(signature.length >= 8);

        assertEquals((byte) 0x89, signature[0]);
        assertEquals((byte) 0x50, signature[1]);
        assertEquals((byte) 0x4E, signature[2]);
        assertEquals((byte) 0x47, signature[3]);
    }
}

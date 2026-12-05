
package com.networkscanner.visualization;

import com.networkscanner.model.BenchmarkResult;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class PerformanceChart {

    private static final String OUTPUT_DIRECTORY = "output";

    public void generateExecutionTimeChart(
            List<BenchmarkResult> results) throws IOException {

        validateResults(results);

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (BenchmarkResult result : results) {

            dataset.addValue(
                    result.getExecutionTimeMillis(),
                    "Execution Time",
                    result.getScanMode()
            );
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Scanning Mode Execution Time",
                "Scanning Mode",
                "Execution Time (Milliseconds)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        saveChart(chart, "execution_time_chart.png");
    }

    public void generateSpeedupChart(
            List<BenchmarkResult> results) throws IOException {

        validateResults(results);

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (BenchmarkResult result : results) {

            dataset.addValue(
                    result.getSpeedup(),
                    "Speedup",
                    result.getScanMode()
            );
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Scanning Mode Speedup",
                "Scanning Mode",
                "Speedup",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        saveChart(chart, "speedup_chart.png");
    }

    public void generateEfficiencyChart(
            List<BenchmarkResult> results) throws IOException {

        validateResults(results);

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (BenchmarkResult result : results) {

            dataset.addValue(
                    result.getEfficiency(),
                    "Efficiency",
                    result.getScanMode()
            );
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Scanning Mode Efficiency",
                "Scanning Mode",
                "Efficiency (%)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        saveChart(chart, "efficiency_chart.png");
    }

    private void validateResults(List<BenchmarkResult> results) {

        if (results == null || results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Benchmark results cannot be empty."
            );
        }
    }

    private void saveChart(
            JFreeChart chart,
            String fileName) throws IOException {

        File directory = new File(OUTPUT_DIRECTORY);

        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException(
                    "Could not create output directory."
            );
        }

        File outputFile = new File(directory, fileName);

        ChartUtils.saveChartAsPNG(
                outputFile,
                chart,
                1200,
                700
        );

        System.out.println(
                "Chart generated: " + outputFile.getAbsolutePath()
        );
    }
}


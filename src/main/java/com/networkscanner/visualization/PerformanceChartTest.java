
package com.networkscanner.visualization;

import com.networkscanner.model.BenchmarkResult;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class PerformanceChartTest {

    public static void main(String[] args) {

        try {
            List<BenchmarkResult> results = Arrays.asList(

                    new BenchmarkResult(
                            "Sequential",
                            1453000,
                            4,
                            2,
                            2,
                            1,
                            1.0,
                            100.0
                    ),

                    new BenchmarkResult(
                            "Parallel",
                            943000,
                            4,
                            2,
                            2,
                            4,
                            1.54,
                            38.51
                    ),

                    new BenchmarkResult(
                            "Distributed",
                            36362000,
                            4,
                            2,
                            2,
                            2,
                            0.04,
                            2.00
                    )
            );

            PerformanceChart chart = new PerformanceChart();

            chart.generateExecutionTimeChart(results);
            chart.generateSpeedupChart(results);
            chart.generateEfficiencyChart(results);

            verifyFile("output/execution_time_chart.png");
            verifyFile("output/speedup_chart.png");
            verifyFile("output/efficiency_chart.png");

            System.out.println();
            System.out.println("All performance chart tests passed successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void verifyFile(String path) {

        File file = new File(path);

        if (!file.exists() || file.length() == 0) {
            throw new RuntimeException(
                    "Chart file was not generated correctly: " + path
            );
        }

        System.out.println(
                "Verified: " + file.getAbsolutePath()
                + " (" + file.length() + " bytes)"
        );
    }
}

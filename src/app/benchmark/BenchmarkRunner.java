package app.benchmark;

import app.context.InventorySorter;
import app.model.Product;
import app.strategy.QuickSortStrategy;
import app.strategy.SelectionSortStrategy;
import app.strategy.SortResult;
import app.strategy.SortStrategy;
import app.util.CsvDatasetLoader;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BenchmarkRunner {

    private static final int[] TEST_SIZES = {
        100, 200, 400, 600, 800, 900, 1000
    };

    private static final int WARMUP_RUNS = 40;
    private static final int MEASURE_RUNS = 100;
    private static final String OUTPUT_CSV = "benchmark_results.csv";

    private static class BenchmarkRow {
        int n;

        double ssBestMs, ssAvgMs, ssWorstMs;
        long ssBestComp, ssAvgComp, ssWorstComp;

        double qsBestMs, qsAvgMs, qsWorstMs;
        long qsBestComp, qsAvgComp, qsWorstComp;
    }

    public static void runFullBenchmark(List<Product> fullDataset) {

        SortStrategy selectionSort = new SelectionSortStrategy();
        SortStrategy quickSort = new QuickSortStrategy();

        InventorySorter sorter = new InventorySorter(selectionSort);

        System.out.println("\n==========================================================");
        System.out.println(" PENGUJIAN EMPIRIS: SELECTION SORT VS QUICK SORT");
        System.out.println(" Ukuran Data: 7 variasi (n = 100 s.d. 1000)");
        System.out.println(" Warm-up: " + WARMUP_RUNS
                + " | Pengukuran: " + MEASURE_RUNS + " eksekusi");
        System.out.println("==========================================================");

        List<Product> warmupData =
                CsvDatasetLoader.sampleDataset(fullDataset, 200, 99L);

        for (int i = 0; i < WARMUP_RUNS; i++) {

            sorter.setStrategy(selectionSort);
            sorter.executeSort(new ArrayList<>(warmupData));

            sorter.setStrategy(quickSort);
            sorter.executeSort(new ArrayList<>(warmupData));
        }

        List<BenchmarkRow> results = new ArrayList<>();

        for (int n : TEST_SIZES) {

            List<Product> averageCase =
                    CsvDatasetLoader.sampleDataset(fullDataset, n, 42L + n);

            List<Product> ascendingSorted = new ArrayList<>(
                    quickSort.sort(new ArrayList<>(averageCase))
                            .getSortedProducts()
            );

            List<Product> descendingSorted =
                    reverseManual(ascendingSorted);

            List<Product> balancedForQuickSort =
                    buildMedianOrder(ascendingSorted);

            BenchmarkRow row = new BenchmarkRow();
            row.n = n;

            sorter.setStrategy(selectionSort);

            double[] ssBest = measure(sorter, ascendingSorted);
            double[] ssAvg = measure(sorter, averageCase);
            double[] ssWorst = measure(sorter, descendingSorted);

            row.ssBestMs = ssBest[0];
            row.ssBestComp = Math.round(ssBest[1]);

            row.ssAvgMs = ssAvg[0];
            row.ssAvgComp = Math.round(ssAvg[1]);

            row.ssWorstMs = ssWorst[0];
            row.ssWorstComp = Math.round(ssWorst[1]);

            sorter.setStrategy(quickSort);

            double[] qsBest = measure(sorter, balancedForQuickSort);
            double[] qsAvg = measure(sorter, averageCase);
            double[] qsWorst = measure(sorter, ascendingSorted);

            row.qsBestMs = qsBest[0];
            row.qsBestComp = Math.round(qsBest[1]);

            row.qsAvgMs = qsAvg[0];
            row.qsAvgComp = Math.round(qsAvg[1]);

            row.qsWorstMs = qsWorst[0];
            row.qsWorstComp = Math.round(qsWorst[1]);

            results.add(row);

            System.out.printf(
                    Locale.US,
                    "n=%4d | SS(ms) B:%.3f A:%.3f W:%.3f"
                    + " | QS(ms) B:%.3f A:%.3f W:%.3f%n",
                    row.n,
                    row.ssBestMs,
                    row.ssAvgMs,
                    row.ssWorstMs,
                    row.qsBestMs,
                    row.qsAvgMs,
                    row.qsWorstMs
            );
        }

        exportToCsv(results, OUTPUT_CSV);
    }

    private static double[] measure(
            InventorySorter sorter,
            List<Product> data) {

        double totalMs = 0.0;
        long totalComparisons = 0;

        for (int i = 0; i < MEASURE_RUNS; i++) {
            List<Product> testData = new ArrayList<>(data);

            SortResult res = sorter.executeSort(testData);

            totalMs += res.getExecutionTimeMillis();
            totalComparisons += res.getComparisons();
        }

        return new double[] {
            totalMs / MEASURE_RUNS,
            (double) totalComparisons / MEASURE_RUNS
        };
    }

    private static List<Product> reverseManual(
            List<Product> sorted) {

        List<Product> reversed = new ArrayList<>(sorted.size());

        for (int i = sorted.size() - 1; i >= 0; i--) {
            reversed.add(sorted.get(i));
        }

        return reversed;
    }

    private static List<Product> buildMedianOrder(
            List<Product> sorted) {

        List<Product> ordered = new ArrayList<>(sorted);

        fixBestCaseOrder(ordered, 0, ordered.size() - 1);

        return ordered;
    }

    private static void fixBestCaseOrder(
            List<Product> a,
            int low,
            int high) {

        if (low >= high
                || a.get(low).getUnitPrice() == a.get(high).getUnitPrice()) {
            return;
        }

        int mid = low + (high - low) / 2;

        int leftB = mid;
        while (leftB > low
                && a.get(leftB).getUnitPrice() == a.get(leftB + 1).getUnitPrice()) {
            leftB--;
        }

        int rightB = mid;
        while (rightB < high
                && a.get(rightB).getUnitPrice() == a.get(rightB + 1).getUnitPrice()) {
            rightB++;
        }

        boolean leftValid = leftB >= low
                && leftB < high
                && a.get(leftB).getUnitPrice() != a.get(leftB + 1).getUnitPrice();

        boolean rightValid = rightB >= low
                && rightB < high
                && a.get(rightB).getUnitPrice() != a.get(rightB + 1).getUnitPrice();

        int split;
        if (leftValid
                && (!rightValid || Math.abs(leftB - mid) <= Math.abs(rightB - mid))) {
            split = leftB;
        } else if (rightValid) {
            split = rightB;
        } else {
            return;
        }

        fixBestCaseOrder(a, low, split - 1);
        fixBestCaseOrder(a, split + 1, high);

        Product pivot = a.get(split);
        if (split + 1 <= high) {
            a.set(split, a.get(high));
            a.set(high, pivot);
        }
    }

    private static void exportToCsv(
            List<BenchmarkRow> results,
            String filePath) {

        try (PrintWriter pw =
                new PrintWriter(new FileWriter(filePath))) {

            // Header CSV.
            pw.println(
                    "n,"
                    + "ss_best_ms,ss_avg_ms,ss_worst_ms,"
                    + "ss_best_comp,ss_avg_comp,ss_worst_comp,"
                    + "qs_best_ms,qs_avg_ms,qs_worst_ms,"
                    + "qs_best_comp,qs_avg_comp,qs_worst_comp"
            );

            for (BenchmarkRow r : results) {

                pw.printf(
                        Locale.US,
                        "%d,%.6f,%.6f,%.6f,%d,%d,%d,%.6f,%.6f,%.6f,%d,%d,%d%n",
                        r.n, r.ssBestMs, r.ssAvgMs, r.ssWorstMs,
                        r.ssBestComp, r.ssAvgComp, r.ssWorstComp,
                        r.qsBestMs, r.qsAvgMs, r.qsWorstMs,
                        r.qsBestComp, r.qsAvgComp, r.qsWorstComp
                );
            }

            System.out.println(
                    "\nHasil benchmark berhasil disimpan ke: "
                    + filePath
            );

        } catch (IOException e) {

            System.err.println(
                    "Gagal menyimpan CSV benchmark: "
                    + e.getMessage()
            );
        }
    }
}
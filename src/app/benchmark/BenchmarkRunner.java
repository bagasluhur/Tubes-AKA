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

public class BenchmarkRunner {
    private static final int[] TEST_SIZES = {100, 200, 400, 600, 800, 900, 1000};
    private static final int WARMUP_RUNS = 5;
    private static final int MEASURE_RUNS = 20;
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
        System.out.println(" PENGUJIAN EMPIRIS: SELECTION SORT (ITERATIF) VS QUICK SORT (REKURSIF)");
        System.out.println(" Ukuran Data: 7 variasi (n = 100 s.d. 1000) | Rata-rata dari "
                + MEASURE_RUNS + " eksekusi setelah JVM warm-up");
        System.out.println("==========================================================");

        List<Product> warmupData = CsvDatasetLoader.sampleDataset(fullDataset, 200, 99L);
        for (int i = 0; i < WARMUP_RUNS; i++) {
            sorter.setStrategy(selectionSort);
            sorter.executeSort(warmupData);
            sorter.setStrategy(quickSort);
            sorter.executeSort(warmupData);
        }

        List<BenchmarkRow> results = new ArrayList<>();

        for (int n : TEST_SIZES) {
            List<Product> averageCase = CsvDatasetLoader.sampleDataset(fullDataset, n, 42L + n);
            List<Product> ascendingSorted = quickSort.sort(averageCase).getSortedProducts();
            List<Product> descendingSorted = reverseManual(ascendingSorted);
            List<Product> balancedForQuickSort = buildMedianOrder(ascendingSorted);

            BenchmarkRow row = new BenchmarkRow();
            row.n = n;

            // Selection Sort: best (ascending), average (random), worst (descending)
            sorter.setStrategy(selectionSort);
            double[] ssBest = measure(sorter, ascendingSorted);
            double[] ssAvg = measure(sorter, averageCase);
            double[] ssWorst = measure(sorter, descendingSorted);
            row.ssBestMs = ssBest[0];   row.ssBestComp = (long) ssBest[1];
            row.ssAvgMs = ssAvg[0];     row.ssAvgComp = (long) ssAvg[1];
            row.ssWorstMs = ssWorst[0]; row.ssWorstComp = (long) ssWorst[1];

            // Quick Sort: best (median order), average (random), worst (already sorted)
            sorter.setStrategy(quickSort);
            double[] qsBest = measure(sorter, balancedForQuickSort);
            double[] qsAvg = measure(sorter, averageCase);
            double[] qsWorst = measure(sorter, ascendingSorted);
            row.qsBestMs = qsBest[0];   row.qsBestComp = (long) qsBest[1];
            row.qsAvgMs = qsAvg[0];     row.qsAvgComp = (long) qsAvg[1];
            row.qsWorstMs = qsWorst[0]; row.qsWorstComp = (long) qsWorst[1];

            results.add(row);

            System.out.printf("n=%4d | SS(ms) B:%.3f A:%.3f W:%.3f | QS(ms) B:%.3f A:%.3f W:%.3f%n",
                    row.n, row.ssBestMs, row.ssAvgMs, row.ssWorstMs,
                    row.qsBestMs, row.qsAvgMs, row.qsWorstMs);
        }

        exportToCsv(results, OUTPUT_CSV);
    }

    private static double[] measure(InventorySorter sorter, List<Product> data) {
        double totalMs = 0.0;
        long totalComparisons = 0;

        for (int i = 0; i < MEASURE_RUNS; i++) {
            SortResult res = sorter.executeSort(data);
            totalMs += res.getExecutionTimeMillis();
            totalComparisons += res.getComparisons();
        }
        return new double[]{totalMs / MEASURE_RUNS, (double) totalComparisons / MEASURE_RUNS};
    }

    private static List<Product> reverseManual(List<Product> sorted) {
        List<Product> reversed = new ArrayList<>(sorted.size());
        for (int i = sorted.size() - 1; i >= 0; i--) {
            reversed.add(sorted.get(i));
        }
        return reversed;
    }

    private static List<Product> buildMedianOrder(List<Product> sorted) {
        List<Product> result = new ArrayList<>(sorted.size());
        addMedianOrder(sorted, 0, sorted.size() - 1, result);
        return result;
    }

    // Places median element at the end of each segment to match Lomuto pivot (last element)
    private static void addMedianOrder(List<Product> sorted, int low, int high, List<Product> out) {
        if (low > high) return;
        int mid = low + (high - low) / 2;
        addMedianOrder(sorted, low, mid - 1, out);
        addMedianOrder(sorted, mid + 1, high, out);
        out.add(sorted.get(mid));
    }

    private static void exportToCsv(List<BenchmarkRow> results, String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("n,ss_best_ms,ss_avg_ms,ss_worst_ms,ss_best_comp,ss_avg_comp,ss_worst_comp,"
                     + "qs_best_ms,qs_avg_ms,qs_worst_ms,qs_best_comp,qs_avg_comp,qs_worst_comp");
            for (BenchmarkRow r : results) {
                pw.printf("%d,%.6f,%.6f,%.6f,%d,%d,%d,%.6f,%.6f,%.6f,%d,%d,%d%n",
                        r.n,
                        r.ssBestMs, r.ssAvgMs, r.ssWorstMs, r.ssBestComp, r.ssAvgComp, r.ssWorstComp,
                        r.qsBestMs, r.qsAvgMs, r.qsWorstMs, r.qsBestComp, r.qsAvgComp, r.qsWorstComp);
            }
            System.out.println("\nHasil benchmark berhasil disimpan ke: " + filePath);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan CSV benchmark: " + e.getMessage());
        }
    }
}
package app.strategy;

import app.model.Product;
import java.util.List;

public class SortResult {
    private final String algorithmName;
    private final List<Product> sortedProducts;
    private final long executionTimeNanos;
    private final long comparisons;
    private final long swaps;

    public SortResult(String algorithmName, List<Product> sortedProducts,
                      long executionTimeNanos, long comparisons, long swaps) {
        this.algorithmName = algorithmName;
        this.sortedProducts = sortedProducts;
        this.executionTimeNanos = executionTimeNanos;
        this.comparisons = comparisons;
        this.swaps = swaps;
    }

    public String getAlgorithmName() { return algorithmName; }
    public List<Product> getSortedProducts() { return sortedProducts; }
    public long getExecutionTimeNanos() { return executionTimeNanos; }
    public double getExecutionTimeMillis() { return executionTimeNanos / 1_000_000.0; }
    public long getComparisons() { return comparisons; }
    public long getSwaps() { return swaps; }
}
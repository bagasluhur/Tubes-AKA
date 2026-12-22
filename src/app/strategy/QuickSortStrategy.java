package app.strategy;

import app.model.Product;
import java.util.ArrayList;
import java.util.List;

public class QuickSortStrategy implements SortStrategy {

    private long comparisons;
    private long swaps;

    @Override
    public String getAlgorithmName() {
        return "Quick Sort (Rekursif)";
    }

    @Override
    public SortResult sort(List<Product> products) {
        List<Product> arr = new ArrayList<>(products);
        this.comparisons = 0;
        this.swaps = 0;

        long startTime = System.nanoTime();
        if (!arr.isEmpty()) {
            quickSortRecursive(arr, 0, arr.size() - 1);
        }
        long endTime = System.nanoTime();

        return new SortResult(getAlgorithmName(), arr, endTime - startTime, comparisons, swaps);
    }

    private void quickSortRecursive(List<Product> arr, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(arr, low, high);
            quickSortRecursive(arr, low, pivotIndex - 1);
            quickSortRecursive(arr, pivotIndex + 1, high);
        }
    }

    private int partition(List<Product> arr, int low, int high) {
        double pivotPrice = arr.get(high).getUnitPrice();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            comparisons++;
            if (arr.get(j).getUnitPrice() <= pivotPrice) {
                i++;
                if (i != j) {
                    swap(arr, i, j);
                }
            }
        }

        if (i + 1 != high) {
            swap(arr, i + 1, high);
        }
        return i + 1;
    }

    private void swap(List<Product> arr, int i, int j) {
        Product temp = arr.get(i);
        arr.set(i, arr.get(j));
        arr.set(j, temp);
        swaps++;
    }
}
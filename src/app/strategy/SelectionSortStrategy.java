package app.strategy;

import app.model.Product;
import java.util.ArrayList;
import java.util.List;

public class SelectionSortStrategy implements SortStrategy {
    
    @Override
    public String getAlgorithmName() {
        return "Selection Sort (Iteratif)";
    }

    @Override
    public SortResult sort(List<Product> products) {
        List<Product> arr = new  ArrayList<>(products);
        int n = arr.size();
        long comparisons = 0;
        long swaps = 0;

        long startTime = System.nanoTime();

        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n;  j++) {
                comparisons++;
                if (arr.get(j).getUnitPrice() < arr.get(minIndex).getUnitPrice()) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                Product temp = arr.get(i);
                arr.set(i, arr.get(minIndex));
                arr.set(minIndex, temp);
                swaps++;
            }
        }
        long endTime = System.nanoTime();
        return new SortResult(getAlgorithmName(), arr, endTime - startTime, comparisons, swaps);
    }
}

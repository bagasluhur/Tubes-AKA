package app.context;

import app.model.Product;
import app.strategy.SortResult;
import app.strategy.SortStrategy;
import java.util.List;

public class InventorySorter {
    private SortStrategy strategy;

    public InventorySorter(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public SortStrategy getStrategy(){
        return strategy;
    }

    public SortResult executeSort (List<Product> products) {
        if (strategy == null) {
            throw new IllegalStateException("Strategi pengurutan belum dipilih. ");
        }
        return strategy.sort(products);
    }
}

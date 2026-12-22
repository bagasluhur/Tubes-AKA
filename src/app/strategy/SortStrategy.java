package app.strategy;

import app.model.Product;
import java.util.List;

public interface SortStrategy {
    SortResult sort(List<Product> products);
    String getAlgorithmName();
}
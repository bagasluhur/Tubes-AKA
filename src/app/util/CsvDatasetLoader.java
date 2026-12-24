package app.util;

import app.model.Product;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CsvDatasetLoader {

    public static List<Product> loadFromCsv(String filePath) throws IOException {
        List<Product> products = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String headerLine = br.readLine();
            if (headerLine == null) {
                return products;
            }

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] cols = parseCsvLine(line);
                if (cols.length < 9) continue;

                String productId = cols[0].trim();
                String productName = cols[1].trim();
                String category = cols[2].trim().isEmpty() ? "Uncategorized" : cols[2].trim();
                String supplierName = cols[4].trim();

                int stockQty = 0;
                try {
                    stockQty = Integer.parseInt(cols[5].trim());
                } catch (NumberFormatException ignored) {}

                String rawPrice = cols[8].replace("$", "").trim();
                double unitPrice;
                try {
                    unitPrice = Double.parseDouble(rawPrice);
                } catch (NumberFormatException e) {
                    continue;
                }

                products.add(new Product(productId, productName, category, supplierName, stockQty, unitPrice));
            }
        }
        return products;
    }

    public static List<Product> sampleDataset(List<Product> source, int n, long seed) {
        Random random = new Random(seed);
        List<Product> result = new ArrayList<>(n);

        if (source.isEmpty() || n <= 0) {
            return result;
        }

        if (n <= source.size()) {
            List<Product> pool = new ArrayList<>(source);
            for (int i = pool.size() - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                Product temp = pool.get(i);
                pool.set(i, pool.get(j));
                pool.set(j, temp);
            }
            for (int i = 0; i < n; i++) {
                result.add(pool.get(i));
            }
        } else {
            // Bootstrap sampling if requested n exceeds dataset size
            for (int i = 0; i < n; i++) {
                result.add(source.get(random.nextInt(source.size())));
            }
        }
        return result;
    }

    private static String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        tokens.add(current.toString());
        return tokens.toArray(new String[0]);
    }
}
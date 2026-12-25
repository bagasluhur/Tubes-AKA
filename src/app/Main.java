package app;

import app.benchmark.BenchmarkRunner;
import app.context.InventorySorter;
import app.model.Product;
import app.strategy.QuickSortStrategy;
import app.strategy.SelectionSortStrategy;
import app.strategy.SortResult;
import app.strategy.SortStrategy;
import app.util.CsvDatasetLoader;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DEFAULT_CSV_PATH =
            "data/Grocery_Inventory_and_Sales_Dataset.csv";

    public static void main(String[] args) {
        String csvPath = (args.length > 0) ? args[0] : DEFAULT_CSV_PATH;
        List<Product> dataset;

        try {
            dataset = CsvDatasetLoader.loadFromCsv(csvPath);
        } catch (IOException e) {
            System.err.println("Gagal memuat dataset dari: " + csvPath);
            System.err.println("Pastikan file Grocery_Inventory_and_Sales_Dataset.csv tersedia.");
            return;
        }

        if (dataset.isEmpty()) {
            System.err.println("Dataset kosong atau tidak ada baris valid di: " + csvPath);
            return;
        }

        SortStrategy selectionStrategy = new SelectionSortStrategy();
        SortStrategy quickStrategy = new QuickSortStrategy();
        InventorySorter sorter = new InventorySorter(quickStrategy);
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu(dataset.size());
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    sorter.setStrategy(selectionStrategy);
                    runInteractiveSort(scanner, sorter, dataset);
                    break;
                case "2":
                    sorter.setStrategy(quickStrategy);
                    runInteractiveSort(scanner, sorter, dataset);
                    break;
                case "3":
                    BenchmarkRunner.runFullBenchmark(dataset);
                    break;
                case "4":
                    printMiniAdr();
                    break;
                case "0":
                    running = false;
                    System.out.println("Keluar dari aplikasi inventori minimarket.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid. Masukkan angka 0-4.");
            }
        }
        scanner.close();
    }

    private static void printMenu(int totalData) {
        System.out.println("\n====================================================");
        System.out.println(" APLIKASI MANAJEMEN INVENTORI MINIMARKET (CLI)");
        System.out.println(" Total produk dimuat: " + totalData + " item");
        System.out.println("====================================================");
        System.out.println("1. Urutkan Harga (Selection Sort - Iteratif)");
        System.out.println("2. Urutkan Harga (Quick Sort - Rekursif)");
        System.out.println("3. Jalankan Benchmark Lengkap (Export CSV)");
        System.out.println("4. Tampilkan Mini ADR (Ringkasan Keputusan Arsitektur)");
        System.out.println("0. Keluar");
        System.out.print("Pilih menu [0-4]: ");
    }

    private static void runInteractiveSort(Scanner scanner, InventorySorter sorter, List<Product> dataset) {
        System.out.printf("Masukkan jumlah data yang diurutkan (Enter untuk semua %d): ", dataset.size());
        String input = scanner.nextLine().trim();

        int n = dataset.size();
        if (!input.isEmpty()) {
            try {
                n = Integer.parseInt(input);
                if (n <= 0) {
                    System.out.println("Jumlah data harus lebih dari 0.");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Input bukan angka valid.");
                return;
            }
        }

        List<Product> sample = (n == dataset.size())
                ? dataset
                : CsvDatasetLoader.sampleDataset(dataset, n, 42L);

        SortResult result = sorter.executeSort(sample);

        System.out.println("\n----------------------------------------------------");
        System.out.println("Algoritma     : " + result.getAlgorithmName());
        System.out.println("Jumlah Data   : " + sample.size());
        System.out.printf ("Waktu Eksekusi: %.4f ms (%d ns)%n",
                result.getExecutionTimeMillis(), result.getExecutionTimeNanos());
        System.out.println("Perbandingan  : " + result.getComparisons());
        System.out.println("Pertukaran    : " + result.getSwaps());
        System.out.println("----------------------------------------------------");

        printProductTable(result.getSortedProducts());
    }

    private static void printProductTable(List<Product> sorted) {
        System.out.printf("  %-12s | %-26s | %-18s | %5s | %9s%n",
                "ID", "Nama Produk", "Kategori", "Stok", "Harga");
        System.out.println("  " + "-".repeat(82));

        int size = sorted.size();
        if (size <= 10) {
            for (Product p : sorted) {
                printProductRow(p);
            }
        } else {
            for (int i = 0; i < 5; i++) {
                printProductRow(sorted.get(i));
            }
            System.out.println("  ... (" + (size - 10) + " produk lainnya) ...");
            for (int i = size - 5; i < size; i++) {
                printProductRow(sorted.get(i));
            }
        }
    }

    private static void printProductRow(Product p) {
        System.out.printf("  %-12s | %-26s | %-18s | %5d | $%8.2f%n",
                truncate(p.getProductId(), 12),
                truncate(p.getProductName(), 26),
                truncate(p.getCategory(), 18),
                p.getStockQuantity(),
                p.getUnitPrice());
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) return "";
        return (text.length() <= maxLen) ? text : text.substring(0, maxLen - 3) + "...";
    }

    private static void printMiniAdr() {
        System.out.println("\n================ MINI ADR ================");
        System.out.println("Keputusan : Gunakan Quick Sort sebagai default produksi.");
        System.out.println("Alasan    : Rata-rata O(n log n) jauh lebih cepat daripada");
        System.out.println("            Selection Sort yang selalu O(n^2) dengan");
        System.out.println("            n(n-1)/2 perbandingan di semua skenario.");
        System.out.println("Risiko    : Worst case O(n^2) pada data terurut bila");
        System.out.println("            memakai pivot elemen terakhir (Lomuto).");
        System.out.println("Mitigasi  : Randomized Pivot, Median-of-Three, atau Introsort.");
        System.out.println("==========================================");
    }
}
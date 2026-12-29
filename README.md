# Aplikasi Manajemen Inventori Minimarket (CLI)

**Tugas Besar Analisis Kompleksitas Algoritma (`CAK2BAB2`)**  
Program Studi S1 Rekayasa Perangkat Lunak · Fakultas Informatika · Universitas Telkom (2026)  
**Kelas:** `SE-49-01`  
**Dosen Pengampu:** Fauzan Firdaus, S.Kom., M.T.

---

## Anggota Kelompok

| No | Nama Lengkap | NIM |
| :---: | :--- | :---: |
| 1 | Bagas Luhur Pangudi | 103022500021 |
| 2 | Meliana | 103022500017 |
| 3 | Alifa Gian Rafid | 103022500076 |

---

## Deskripsi & User Story

Aplikasi CLI berbasis Java untuk mengurutkan katalog harga produk minimarket secara *ascending* (termurah ke termahal) sekaligus membandingkan kinerja dua algoritma pengurutan: **Selection Sort (Iteratif)** dan **Quick Sort (Rekursif, Lomuto Partition)**.

> **User Story:**  
> *"Sebagai staf gudang minimarket, saya ingin mengurutkan daftar produk berdasarkan harga satuan, sehingga saya bisa menyusun katalog dari termurah ke termahal."*

---

## Arsitektur & Algoritma

Aplikasi menerapkan **Strategy Pattern** melalui antarmuka `SortStrategy` dan kelas konteks `InventorySorter` sehingga algoritma pengurutan dapat ditukar secara dinamis saat runtime tanpa mengubah alur utama program. Kedua algoritma diimplementasikan secara manual tanpa menggunakan library *sorting* atau *searching* bawaan Java:

- **`SelectionSortStrategy` (Iteratif):** selalu memindai seluruh sisa elemen untuk mencari harga terkecil tanpa *early exit*, sehingga jumlah perbandingannya tetap $\frac{n(n-1)}{2}$ di semua skenario ($\Theta(n^2)$).
- **`QuickSortStrategy` (Rekursif — Lomuto Partition):** menggunakan elemen terakhir (`high`) sebagai *pivot*, syarat perbandingan `<= pivotPrice`, serta penjagaan *swap* (`if (i != j)` dan `if (i + 1 != high)`).

---

## Struktur Direktori

```text
Tubes-AKA/
├── data/
│   └── Grocery_Inventory_and_Sales_Dataset.csv   # Dataset asli (990 produk, 16 kolom)
├── src/
│   └── app/
│       ├── Main.java                             # Menu utama CLI & tampilan Mini ADR
│       ├── model/
│       │   └── Product.java                      # Model atribut produk
│       ├── context/
│       │   └── InventorySorter.java              # Konteks Strategy Pattern
│       ├── strategy/
│       │   ├── SortStrategy.java                 # Interface strategi pengurutan
│       │   ├── SortResult.java                   # Penyimpan hasil, waktu, perbandingan, & swap
│       │   ├── SelectionSortStrategy.java        # Implementasi Selection Sort (iteratif)
│       │   └── QuickSortStrategy.java            # Implementasi Quick Sort (rekursif Lomuto)
│       ├── util/
│       │   └── CsvDatasetLoader.java             # Parser CSV manual & sampling dataset
│       └── benchmark/
│           └── BenchmarkRunner.java              # Pengujian 3 skenario & ekspor CSV
├── benchmark_results.csv                         # Hasil benchmark empiris (n = 100 s.d. 1.000)
├── .gitignore                                    # Mengabaikan bin/, *.class, dan .vscode/
└── README.md
```

*(Folder `bin/` akan dibuat otomatis saat proses kompilasi dan diabaikan oleh `.gitignore`.)*

---

## Prasyarat

Pastikan **Java Development Kit (JDK)** sudah terpasang dan terbaca dari terminal:

```bash
java -version
javac -version
```

---

## Cara Kompilasi & Eksekusi (Terminal)

Pastikan terminal berada di **folder utama repository** (`Tubes-AKA/`), lalu jalankan:

**1. Compile:**

```bash
javac -d bin src/app/model/*.java src/app/strategy/*.java src/app/context/*.java src/app/util/*.java src/app/benchmark/*.java src/app/Main.java
```

**2. Run:**

```bash
java -cp bin app.Main
```

*(Opsional: jika file CSV berada di luar folder `data/`, sertakan path file sebagai argumen.)*

```bash
java -cp bin app.Main "path/ke/Grocery_Inventory_and_Sales_Dataset.csv"
```

---

## Fitur Menu CLI

| Menu | Fungsi |
| :---: | :--- |
| **`1`** | Urutkan harga produk dengan **Selection Sort (Iteratif)**; pilih jumlah data `n` atau tekan **Enter** untuk semua `990` produk. |
| **`2`** | Urutkan harga produk dengan **Quick Sort (Rekursif — Lomuto)**; menampilkan waktu eksekusi (`ms` & `ns`), jumlah perbandingan, dan jumlah *swap*. |
| **`3`** | Jalankan **Benchmark Lengkap** (`n = 100, 200, 400, 600, 800, 900, 1000`) dan ekspor hasilnya ke `benchmark_results.csv`. |
| **`4`** | Tampilkan ringkasan **Mini ADR** (keputusan arsitektur). |
| **`0`** | Keluar dari aplikasi. |

> **Catatan:** Menjalankan **Menu `3`** akan menimpa isi `benchmark_results.csv`. Jika hanya ingin mencoba atau mendemokan aplikasi tanpa mengubah data acuan laporan/poster, cukup gunakan **Menu `1`, `2`, dan `4`**.

---

## Dataset & Metodologi Pengujian

- **Dataset:** *Grocery Inventory and Sales Dataset* — **990 produk**, **16 kolom**, **7 kategori** (1 baris kosong pada kolom kategori dipetakan menjadi `"Uncategorized"`), **350 supplier**, dan **112 harga unik** di rentang **`$0.20` – `$98.43`**.
- **Sampling:** *Fisher-Yates shuffle* tanpa pengembalian untuk `n ≤ 990`, dan *bootstrap sampling* (dengan pengembalian) untuk **`n = 1.000`**.
- **Konfigurasi Benchmark:**
  - Ukuran data: `n = 100, 200, 400, 600, 800, 900, 1000`
  - *Warm-up*: **`40`** kali eksekusi (data `n = 200`) sebelum pengukuran
  - Pengukuran: rata-rata dari **`100`** kali eksekusi per skenario menggunakan salinan data baru (waktu salin tidak ikut dihitung)
- **Skenario Uji:**
  - **Best Case:** *ascending* (Selection Sort) · susunan partisi seimbang `fixBestCaseOrder` (Quick Sort)
  - **Average Case:** sampel acak dari dataset untuk kedua algoritma
  - **Worst Case:** *descending* (Selection Sort) · *ascending* (Quick Sort Lomuto dengan pivot `high`)

---

## Ringkasan Hasil Benchmark (`n = 1.000`)

Data mengacu pada `benchmark_results.csv` yang tersinkronisasi dengan laporan dan poster:

| Skenario | Selection Sort (ms) | Quick Sort (ms) | Selection Sort (comp) | Quick Sort (comp) |
| :--- | :---: | :---: | :---: | :---: |
| **Best Case** | `0.859595` | `0.076996` | `499,500` | `25,362` |
| **Average Case** | `0.860939` | `0.103180` | `499,500` | `27,392` |
| **Worst Case** | `0.958420` | `1.630678` | `499,500` | `499,500` |

- Pada `n = 1.000`, **Quick Sort** sekitar **`8.34×` lebih cepat** dan **`18.24×` lebih sedikit perbandingan** di *average case* (serta sekitar **`11.16×` lebih cepat** di *best case*).
- Di *worst case* (data *ascending* dengan pivot akhir Lomuto), keduanya melakukan tepat **`499,500`** perbandingan, dan Quick Sort sekitar **`1.70×` lebih lambat** akibat overhead rekursi dan percabangan.
- Nilai perbandingan Quick Sort pada *best* (`25,362`) dan *average* (`27,392`) berada di atas kurva teoretis data unik karena dataset hanya memiliki **112 harga unik** yang menumpuk pada aturan partisi `<= pivot`.
- Waktu eksekusi (`ms`) dapat sedikit bervariasi di perangkat atau kondisi beban JVM yang berbeda, sedangkan jumlah perbandingan umumnya tetap sama.

---

## Ringkasan Keputusan Arsitektur (Mini ADR)

- **Keputusan:** Gunakan **Quick Sort** sebagai algoritma *default* produksi (Selection Sort tetap dipertahankan sebagai pembanding).
- **Alasan:** Kompleksitas rata-rata $\Theta(n \log n)$ jauh lebih efisien dibanding Selection Sort yang selalu $\Theta(n^2)$ dengan $\frac{n(n-1)}{2}$ perbandingan di semua kondisi.
- **Risiko:** *Worst case* $O(n^2)$ muncul pada data terurut ketika pivot selalu diambil dari elemen terakhir (Lomuto), serta penumpukan perbandingan akibat banyaknya harga duplikat.
- **Mitigasi:** Terapkan **Randomized Pivot**, **Median-of-Three**, **Introsort** sebagai pengaman kedalaman rekursi, dan **Three-Way Partition** untuk menangani harga kembar.

---

## Referensi

1. Shuvo, S. A. — *Grocery Inventory and Sales Dataset*, Kaggle.  
   [https://www.kaggle.com/datasets/salahuddinahmedshuvo/grocery-inventory-and-sales-dataset](https://www.kaggle.com/datasets/salahuddinahmedshuvo/grocery-inventory-and-sales-dataset)
2. Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. (2009). *Introduction to Algorithms* (3rd Ed.). MIT Press.
3. Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.
4. Repositori Proyek: [https://github.com/bagasluhur/Tubes-AKA](https://github.com/bagasluhur/Tubes-AKA)
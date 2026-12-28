# Fitur Urutkan Restoran berdasarkan Rating

Tugas Besar Analisis Kompleksitas Algoritma — implementasi dan perbandingan performa **Insertion Sort (Iteratif)** dan **Merge Sort (Rekursif)** menggunakan **Strategy Pattern** pada dataset **Zomato Restaurants Data**.

> **User Story:** *"Sebagai pengguna aplikasi kuliner, saya ingin mengurutkan daftar restoran berdasarkan rating, sehingga saya bisa menemukan restoran terbaik lebih dulu."*

---

## Deskripsi Proyek & Ketentuan Utama
- **Dataset:** [Zomato Restaurants Data (Kaggle)](https://www.kaggle.com/datasets/shrutimehta/zomato-restaurants-data)
- **Kolom yang digunakan:** `Aggregate rating` (kunci pengurutan), `Restaurant Name`, `City`, dan `Cuisines`.
- **Arah & sifat pengurutan:** *Descending* (rating tertinggi ke terendah) dan **stabil** (mempertahankan urutan asli jika rating sama).
- **Algoritma wajib (implementasi manual):**
  - `InsertionSortStrategy` — Insertion Sort (Iteratif)
  - `MergeSortStrategy` — Merge Sort (Rekursif)
- **Bebas fungsi sort/search bawaan:** Seluruh proses pengurutan, pengacakan sampel (*Fisher-Yates*), penyusunan skenario uji, hingga pengurutan daftar ukuran `n` ditulis manual.
- **Data pengujian:** Diambil melalui *sampling* dari dataset asli (menggunakan *bootstrap*/duplikasi otomatis bila `n` melebihi jumlah baris dataset).

---

## Arsitektur Strategy Pattern

Kedua algoritma pengurutan diakses melalui satu kontrak interface `SortStrategy`, sehingga dapat saling ditukar di `RestaurantSorter` tanpa mengubah kode pemanggil pada `Main` maupun `BenchmarkRunner`.

```mermaid
classDiagram
    class SortStrategy {
        <<interface>>
        +getName() String
        +sort(data: List~Restaurant~) SortResult
    }

    class InsertionSortStrategy {
        +getName() String
        +sort(data: List~Restaurant~) SortResult
    }

    class MergeSortStrategy {
        -comparisons: long
        +getName() String
        +sort(data: List~Restaurant~) SortResult
        -mergeSort(arr, left, right)
        -merge(arr, left, mid, right)
    }

    class RestaurantSorter {
        -strategy: SortStrategy
        +setStrategy(strategy: SortStrategy)
        +executeSort(data: List~Restaurant~) SortResult
    }

    class SortResult {
        -algorithmName: String
        -sortedData: List~Restaurant~
        -executionTimeNs: long
        -comparisons: long
    }

    class Restaurant {
        -name: String
        -city: String
        -cuisines: String
        -rating: double
    }

    SortStrategy <|.. InsertionSortStrategy
    SortStrategy <|.. MergeSortStrategy
    RestaurantSorter o--> SortStrategy
    SortStrategy ..> SortResult
    SortResult o--> Restaurant
```

---

## Struktur Folder

```text
AKA-TUBES/
├── data/
│   └── zomato.csv
├── src/
│   ├── Restaurant.java
│   ├── SortResult.java
│   ├── SortStrategy.java
│   ├── InsertionSortStrategy.java
│   ├── MergeSortStrategy.java
│   ├── RestaurantSorter.java
│   ├── DatasetLoader.java
│   ├── BenchmarkRunner.java
│   └── Main.java
├── results/
│   ├── benchmark.csv
│   ├── grafik_waktu_eksekusi.png
│   └── grafik_perbandingan.png
├── scripts/
│   └── plot_benchmark.py
├── .gitignore
└── README.md
```

---

## Persiapan Dataset
1. Unduh dataset dari [Kaggle - Zomato Restaurants Data](https://www.kaggle.com/datasets/shrutimehta/zomato-restaurants-data).
2. Ekstrak file zip yang diunduh, lalu salin file `zomato.csv`.
3. Letakkan file tersebut ke dalam folder `data/zomato.csv`.
4. Semua baris termasuk restoran dengan rating `0` tetap diikutkan dalam pengujian (nilai `Cuisines` kosong diisi `"-"`).

---

## Cara Menjalankan Program

### 1. Compile dan Jalankan Aplikasi CLI (Java)
Pastikan terminal berada di folder utama proyek:

```powershell
javac -d bin src\*.java
java -cp bin Main
```
*(Pengguna macOS/Linux/Git Bash: ganti `\` menjadi `/`.)*

### 2. Menu CLI
Program berjalan dalam *looping* dan baru berhenti ketika pengguna menekan **0**:
- `1` — Urutkan sampel aktif menggunakan **Insertion Sort (Iteratif)**
- `2` — Urutkan sampel aktif menggunakan **Merge Sort (Rekursif)**
- `3` — Bandingkan kedua algoritma pada sampel aktif (waktu eksekusi & jumlah perbandingan)
- `4` — Ubah ukuran sampel aktif (sampling ulang dari CSV)
- `5` — Lihat contoh data sampel aktif sebelum diurutkan
- `6` — Atur daftar ukuran `n` benchmark secara fleksibel (default: `100, 200, 400, 600, 800, 1000`)
- `7` — Jalankan benchmark lengkap (`daftar ukuran n × 3 skenario`, rata-rata 5 percobaan, seed `42`) dan simpan ke `results/benchmark.csv`
- `0` — Keluar dari program

### 3. Visualisasi Grafik (Opsional via Python)
Setelah `results/benchmark.csv` terbentuk dari menu `7`:

```powershell
py -m pip install matplotlib
py scripts\plot_benchmark.py
```

Script ini menghasilkan dua grafik di folder `results/`:
- `results/grafik_waktu_eksekusi.png`
- `results/grafik_perbandingan.png`

*(Alternatif tanpa Python: buka `results/benchmark.csv` di Excel atau Google Sheets untuk membuat line chart per skenario.)*

---

## Skenario & Hasil Pengujian
Benchmark dilakukan pada 3 skenario dengan `DEFAULT_SEED = 42` dan `DEFAULT_TRIALS = 5` (dilengkapi *JVM warmup*):
- **`almost_sorted` (*Best Case*):** 95% data terurut *descending* ditambah 5% data baru dari dataset di bagian akhir.
- **`random` (*Average Case*):** Data acak hasil *sampling* dataset asli.
- **`reversed` (*Worst Case*):** Data terurut *ascending* (kebalikan dari urutan target *descending*).

### Tabel Ringkasan Hasil
> *Tempelkan tabel hasil dari output menu `7` atau isi file `results/benchmark.csv` di sini setelah pengujian selesai.*

### Grafik Perbandingan
![Grafik Waktu Eksekusi](results/grafik_waktu_eksekusi.png)
![Grafik Jumlah Perbandingan](results/grafik_perbandingan.png)
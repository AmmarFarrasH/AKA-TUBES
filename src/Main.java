import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static final String DATASET_PATH = "data/zomato.csv";
    private static final String BENCHMARK_CSV_PATH = "results/benchmark.csv";
    private static final int DISPLAY_LIMIT = 15;

    public static void main(String[] args) {
        List<Restaurant> fullDataset;
        try {
            fullDataset = DatasetLoader.loadFromCsv(DATASET_PATH);
        } catch (IOException e) {
            System.out.println("Gagal membaca dataset di '" + DATASET_PATH + "'.");
            System.out.println("Detail: " + e.getMessage());
            System.out.println("Pastikan file zomato.csv sudah diletakkan di folder data/.");
            return;
        }

        if (fullDataset.isEmpty()) {
            System.out.println("Dataset tidak memiliki baris data yang valid.");
            return;
        }

        int activeSize = Math.min(100, fullDataset.size());
        List<Restaurant> activeSample = BenchmarkRunner.sampleData(
                fullDataset, activeSize, new Random(BenchmarkRunner.DEFAULT_SEED));

        // Daftar ukuran n untuk benchmark (fleksibel, bisa diubah dari menu 6)
        int[] benchmarkSizes = BenchmarkRunner.DEFAULT_SIZES.clone();

        RestaurantSorter sorter = new RestaurantSorter();
        SortStrategy insertionSort = new InsertionSortStrategy();
        SortStrategy mergeSort = new MergeSortStrategy();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("======================================================");
        System.out.println("  REKOMENDASI RESTORAN ZOMATO (B35 - SORTING RATING)  ");
        System.out.println("======================================================");
        System.out.println("Total data terbaca dari CSV : " + fullDataset.size() + " restoran");
        System.out.println("Ukuran sampel aktif saat ini: " + activeSample.size() + " restoran");

        // Looping utama CLI: program hanya berhenti ketika user memasukkan 0
        while (running) {
            printMenu(activeSample.size(), benchmarkSizes);
            System.out.print("Pilih menu [0-7]: ");
            String input = scanner.nextLine().trim();

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("\nInput tidak valid. Masukkan angka 0 sampai 7.");
                continue;
            }

            switch (choice) {
                case 1:
                    sorter.setStrategy(insertionSort);
                    SortResult insResult = sorter.executeSort(activeSample);
                    printSortSummary(insResult);
                    printRestaurants(insResult.getSortedData(), DISPLAY_LIMIT);
                    break;

                case 2:
                    sorter.setStrategy(mergeSort);
                    SortResult mrgResult = sorter.executeSort(activeSample);
                    printSortSummary(mrgResult);
                    printRestaurants(mrgResult.getSortedData(), DISPLAY_LIMIT);
                    break;

                case 3:
                    sorter.setStrategy(insertionSort);
                    SortResult cmpIns = sorter.executeSort(activeSample);
                    sorter.setStrategy(mergeSort);
                    SortResult cmpMrg = sorter.executeSort(activeSample);

                    System.out.println("\n=== PERBANDINGAN PADA SAMPEL AKTIF (n = " + activeSample.size() + ") ===");
                    printSortSummary(cmpIns);
                    printSortSummary(cmpMrg);
                    break;

                case 4:
                    System.out.print("Masukkan ukuran sampel baru (misal 100 - 1000): ");
                    String sizeInput = scanner.nextLine().trim();
                    try {
                        int newSize = Integer.parseInt(sizeInput);
                        if (newSize <= 0) {
                            System.out.println("Ukuran sampel harus lebih dari 0.");
                        } else {
                            activeSample = BenchmarkRunner.sampleData(
                                    fullDataset, newSize, new Random(BenchmarkRunner.DEFAULT_SEED + newSize));
                            System.out.println("Sampel aktif diperbarui menjadi " + activeSample.size() + " restoran.");
                            if (newSize > fullDataset.size()) {
                                System.out.println("(Catatan: menggunakan bootstrap/duplikasi karena n > ukuran dataset asli.)");
                            }
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Ukuran sampel harus berupa bilangan bulat.");
                    }
                    break;

                case 5:
                    System.out.println("\n=== CONTOH DATA SAMPEL AKTIF (SEBELUM DIURUTKAN) ===");
                    printRestaurants(activeSample, DISPLAY_LIMIT);
                    break;

                case 6:
                    System.out.println("\nDaftar ukuran n saat ini: [" + BenchmarkRunner.formatSizes(benchmarkSizes) + "]");
                    System.out.println("Masukkan daftar ukuran n baru, dipisah koma atau spasi");
                    System.out.println("(contoh: 100, 250, 500, 1000, 2000, 5000)");
                    System.out.print("Ketik 'default' untuk reset, atau Enter untuk batal: ");
                    String rawSizesInput = scanner.nextLine().trim();

                    if (rawSizesInput.isEmpty()) {
                        System.out.println("Perubahan dibatalkan. Daftar ukuran n tetap sama.");
                    } else if (rawSizesInput.equalsIgnoreCase("default")) {
                        benchmarkSizes = BenchmarkRunner.DEFAULT_SIZES.clone();
                        System.out.println("Daftar ukuran n direset ke default: ["
                                + BenchmarkRunner.formatSizes(benchmarkSizes) + "]");
                    } else {
                        try {
                            int[] newSizes = parseSizesInput(rawSizesInput);
                            benchmarkSizes = newSizes;
                            System.out.println("Daftar ukuran n diperbarui: ["
                                    + BenchmarkRunner.formatSizes(benchmarkSizes) + "]");

                            if (benchmarkSizes.length < 6) {
                                System.out.println("(Peringatan: ketentuan tugas meminta minimal 6 ukuran data untuk pengujian.)");
                            }
                            if (benchmarkSizes[benchmarkSizes.length - 1] > fullDataset.size()) {
                                System.out.println("(Catatan: ukuran n > " + fullDataset.size()
                                        + " akan memakai bootstrap/duplikasi dari dataset asli.)");
                            }
                            if (benchmarkSizes[benchmarkSizes.length - 1] > 20000) {
                                System.out.println("(Catatan: ukuran > 20000 mungkin membuat Insertion Sort worst case berjalan agak lama.)");
                            }
                        } catch (IllegalArgumentException e) {
                            System.out.println("Gagal memperbarui ukuran n: " + e.getMessage());
                        }
                    }
                    break;

                case 7:
                    try {
                        BenchmarkRunner.runFullBenchmark(fullDataset, benchmarkSizes, BENCHMARK_CSV_PATH);
                        System.out.println("Jalankan 'python scripts/plot_benchmark.py' untuk membuat grafik terbaru.");
                    } catch (IOException | IllegalArgumentException e) {
                        System.out.println("Gagal menjalankan benchmark: " + e.getMessage());
                    }
                    break;

                case 0:
                    System.out.println("\nKeluar dari program. Terima kasih!");
                    running = false;
                    break;

                default:
                    System.out.println("\nPilihan tidak dikenali. Tekan 0 jika ingin keluar.");
                    break;
            }
        }

        scanner.close();
    }

    private static int[] parseSizesInput(String input) {
        String[] tokens = input.trim().split("[,\\s]+");
        List<Integer> list = new ArrayList<>();

        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            int value;
            try {
                value = Integer.parseInt(token);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + token + "' bukan bilangan bulat yang valid.");
            }
            if (value <= 0) {
                throw new IllegalArgumentException("Ukuran n harus lebih besar dari 0 (ditemukan: " + value + ").");
            }
            list.add(value);
        }

        if (list.isEmpty()) {
            throw new IllegalArgumentException("Tidak ada angka ukuran n yang dimasukkan.");
        }

        int[] raw = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            raw[i] = list.get(i);
        }
        return BenchmarkRunner.sortAndDeduplicateSizes(raw);
    }

    private static void printMenu(int currentSize, int[] benchmarkSizes) {
        System.out.println("\n--------------------- MENU UTAMA ---------------------");
        System.out.println("1. Urutkan sampel aktif (n=" + currentSize + ") - Insertion Sort (Iteratif)");
        System.out.println("2. Urutkan sampel aktif (n=" + currentSize + ") - Merge Sort (Rekursif)");
        System.out.println("3. Bandingkan kedua algoritma pada sampel aktif");
        System.out.println("4. Ubah ukuran sampel aktif (sampling ulang dari CSV)");
        System.out.println("5. Lihat contoh data sampel aktif (belum diurutkan)");
        System.out.println("6. Atur daftar ukuran n benchmark [" + BenchmarkRunner.formatSizes(benchmarkSizes) + "]");
        System.out.println("7. Jalankan Benchmark (" + benchmarkSizes.length + " ukuran x 3 skenario) & simpan CSV");
        System.out.println("0. Keluar");
        System.out.println("------------------------------------------------------");
    }

    private static void printSortSummary(SortResult result) {
        System.out.printf(Locale.US,
                "%n[%s]%n  Waktu eksekusi     : %.4f ms (%d ns)%n  Jumlah perbandingan: %d%n",
                result.getAlgorithmName(),
                result.getExecutionTimeMs(),
                result.getExecutionTimeNs(),
                result.getComparisons());
    }

    private static void printRestaurants(List<Restaurant> list, int limit) {
        int showCount = Math.min(limit, list.size());
        System.out.println("\nMenampilkan " + showCount + " dari " + list.size() + " restoran:");
        System.out.printf("%-4s | %-6s | %-30s | %-16s | %-28s%n",
                "No", "Rating", "Nama Restoran", "Kota", "Cuisines");
        System.out.println("------------------------------------------------------------------------------------------------");
        for (int i = 0; i < showCount; i++) {
            Restaurant r = list.get(i);
            System.out.printf(Locale.US, "%-4d | %-6.1f | %-30s | %-16s | %-28s%n",
                    i + 1,
                    r.getRating(),
                    truncate(r.getName(), 30),
                    truncate(r.getCity(), 16),
                    truncate(r.getCuisines(), 28));
        }
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) {
            return "-";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }
}
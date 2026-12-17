import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class BenchmarkRunner {
    // Parameter final eksperimen
    public static final long DEFAULT_SEED = 42L;
    public static final int[] DEFAULT_SIZES = {100, 200, 400, 600, 800, 1000};
    public static final int DEFAULT_TRIALS = 5;
    public static final double DEFAULT_NEW_DATA_RATIO = 0.05; // 95% terurut desc + 5% data baru di akhir

    private static final String[] SCENARIOS = {"almost_sorted", "random", "reversed"};

    /**
     * Mengurutkan menaik dan menghapus duplikat ukuran n secara manual
     * agar proyek bebas dari fungsi sort bawaan Java.
     */
    public static int[] sortAndDeduplicateSizes(int[] rawSizes) {
        if (rawSizes == null || rawSizes.length == 0) {
            return new int[0];
        }

        int[] sorted = new int[rawSizes.length];
        for (int i = 0; i < rawSizes.length; i++) {
            sorted[i] = rawSizes[i];
        }

        for (int i = 1; i < sorted.length; i++) {
            int key = sorted[i];
            int j = i - 1;
            while (j >= 0 && sorted[j] > key) {
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = key;
        }

        int uniqueCount = 1;
        for (int i = 1; i < sorted.length; i++) {
            if (sorted[i] != sorted[i - 1]) {
                sorted[uniqueCount] = sorted[i];
                uniqueCount++;
            }
        }

        int[] result = new int[uniqueCount];
        for (int i = 0; i < uniqueCount; i++) {
            result[i] = sorted[i];
        }
        return result;
    }

    public static String formatSizes(int[] sizes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(sizes[i]);
        }
        return sb.toString();
    }

    /**
     * Sampling dari dataset asli (bukan data buatan):
     * - Jika n <= ukuran dataset: acak tanpa pengulangan (Fisher-Yates manual).
     * - Jika n > ukuran dataset: bootstrap/duplikasi dengan pengulangan.
     */
    public static List<Restaurant> sampleData(List<Restaurant> source, int n, Random random) {
        if (source.isEmpty()) {
            throw new IllegalArgumentException("Dataset sumber kosong.");
        }

        List<Restaurant> result = new ArrayList<>(n);

        if (n <= source.size()) {
            List<Restaurant> pool = new ArrayList<>(source);
            for (int i = pool.size() - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                Restaurant temp = pool.get(i);
                pool.set(i, pool.get(j));
                pool.set(j, temp);
            }
            for (int i = 0; i < n; i++) {
                result.add(pool.get(i));
            }
        } else {
            for (int i = 0; i < n; i++) {
                result.add(source.get(random.nextInt(source.size())));
            }
        }

        return result;
    }

    /**
     * Menyusun skenario uji menggunakan Merge Sort buatan sendiri.
     */
    private static List<Restaurant> buildScenarioData(List<Restaurant> baseSample, String scenario) {
        MergeSortStrategy helperSorter = new MergeSortStrategy();

        if (scenario.equals("random")) {
            return new ArrayList<>(baseSample);
        }

        if (scenario.equals("almost_sorted")) {
            int total = baseSample.size();
            int newCount = Math.min(total, Math.max(1, (int) Math.round(total * DEFAULT_NEW_DATA_RATIO)));
            int sortedCount = total - newCount;

            List<Restaurant> firstPart = new ArrayList<>(sortedCount);
            for (int i = 0; i < sortedCount; i++) {
                firstPart.add(baseSample.get(i));
            }

            List<Restaurant> arranged = new ArrayList<>(helperSorter.sort(firstPart).getSortedData());
            for (int i = sortedCount; i < total; i++) {
                arranged.add(baseSample.get(i));
            }
            return arranged;
        }

        if (scenario.equals("reversed")) {
            List<Restaurant> desc = new ArrayList<>(helperSorter.sort(baseSample).getSortedData());
            int left = 0;
            int right = desc.size() - 1;
            while (left < right) {
                Restaurant temp = desc.get(left);
                desc.set(left, desc.get(right));
                desc.set(right, temp);
                left++;
                right--;
            }
            return desc;
        }

        throw new IllegalArgumentException("Skenario tidak dikenal: " + scenario);
    }

    public static void runFullBenchmark(List<Restaurant> fullDataset, int[] sizes, String outputCsvPath)
            throws IOException {
        int[] orderedSizes = sortAndDeduplicateSizes(sizes);
        if (orderedSizes.length == 0) {
            throw new IllegalArgumentException("Daftar ukuran n tidak boleh kosong.");
        }

        boolean hasBootstrap = false;
        for (int n : orderedSizes) {
            if (n > fullDataset.size()) {
                hasBootstrap = true;
                break;
            }
        }

        SortStrategy[] strategies = {
            new InsertionSortStrategy(),
            new MergeSortStrategy()
        };
        String[] csvNames = {"Insertion Sort", "Merge Sort"};
        RestaurantSorter sorter = new RestaurantSorter();

        // Warmup JVM agar optimasi JIT tidak membuat hasil ukuran awal melompat tinggi
        List<Restaurant> warmupSample = sampleData(
                fullDataset, Math.min(100, fullDataset.size()), new Random(DEFAULT_SEED));
        for (int w = 0; w < 5; w++) {
            for (SortStrategy strategy : strategies) {
                sorter.setStrategy(strategy);
                sorter.executeSort(warmupSample);
            }
        }

        Path outPath = Paths.get(outputCsvPath);
        if (outPath.getParent() != null) {
            Files.createDirectories(outPath.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outPath, StandardCharsets.UTF_8)) {
            writer.write("size,scenario,algorithm,avg_time_ms,avg_time_ns,avg_comparisons");
            writer.newLine();

            System.out.println("\n=== HASIL BENCHMARK (RATA-RATA " + DEFAULT_TRIALS + " PERCOBAAN) ===");
            System.out.println("Daftar ukuran n: [" + formatSizes(orderedSizes) + "] | Seed: " + DEFAULT_SEED);
            if (hasBootstrap) {
                System.out.println("(Catatan: bootstrap/duplikasi dipakai untuk n > " + fullDataset.size() + ".)");
            }
            System.out.printf("%-8s | %-14s | %-14s | %-12s | %-14s%n",
                    "n", "Skenario", "Algoritma", "Waktu (ms)", "Perbandingan");
            System.out.println("-------------------------------------------------------------------------");

            for (int n : orderedSizes) {
                for (String scenario : SCENARIOS) {
                    long[] totalNs = new long[strategies.length];
                    long[] totalComparisons = new long[strategies.length];

                    for (int t = 0; t < DEFAULT_TRIALS; t++) {
                        // Kedua algoritma menerima data sampel yang persis sama pada tiap percobaan
                        Random trialRandom = new Random(DEFAULT_SEED + n * 100L + t);
                        List<Restaurant> baseSample = sampleData(fullDataset, n, trialRandom);
                        List<Restaurant> scenarioData = buildScenarioData(baseSample, scenario);

                        for (int s = 0; s < strategies.length; s++) {
                            sorter.setStrategy(strategies[s]);
                            SortResult result = sorter.executeSort(scenarioData);
                            totalNs[s] += result.getExecutionTimeNs();
                            totalComparisons[s] += result.getComparisons();
                        }
                    }

                    for (int s = 0; s < strategies.length; s++) {
                        double avgNs = (double) totalNs[s] / DEFAULT_TRIALS;
                        double avgMs = avgNs / 1_000_000.0;
                        double avgComp = (double) totalComparisons[s] / DEFAULT_TRIALS;

                        System.out.printf(Locale.US, "%-8d | %-14s | %-14s | %-12.4f | %-14.2f%n",
                                n, scenario, csvNames[s], avgMs, avgComp);

                        writer.write(String.format(Locale.US, "%d,%s,%s,%.4f,%.0f,%.2f",
                                n, scenario, csvNames[s], avgMs, avgNs, avgComp));
                        writer.newLine();
                    }
                }
            }
        }

        System.out.println("\nData benchmark berhasil disimpan ke: " + outputCsvPath);
    }
}
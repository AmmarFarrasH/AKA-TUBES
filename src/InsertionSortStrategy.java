import java.util.ArrayList;
import java.util.List;

public class InsertionSortStrategy implements SortStrategy {

    @Override
    public String getName() {
        return "Insertion Sort (Iteratif)";
    }

    @Override
    public SortResult sort(List<Restaurant> data) {
        // Salin list sebelum timer agar data asal tidak berubah
        // dan biaya penyalinan tidak tercampur ke waktu algoritma.
        List<Restaurant> arr = new ArrayList<>(data);
        int n = arr.size();
        long comparisons = 0;

        long startTime = System.nanoTime();

        for (int i = 1; i < n; i++) {
            Restaurant key = arr.get(i);
            int j = i - 1;

            // Descending (<) menjaga stabilitas: elemen dengan rating sama
            // tidak digeser sehingga urutan asli tetap dipertahankan.
            while (j >= 0) {
                comparisons++;
                if (arr.get(j).getRating() < key.getRating()) {
                    arr.set(j + 1, arr.get(j));
                    j--;
                } else {
                    break;
                }
            }
            arr.set(j + 1, key);
        }

        long endTime = System.nanoTime();

        return new SortResult(getName(), arr, endTime - startTime, comparisons);
    }
}
import java.util.ArrayList;
import java.util.List;

public class MergeSortStrategy implements SortStrategy {
    private long comparisons;

    @Override
    public String getName() {
        return "Merge Sort (Rekursif)";
    }

    @Override
    public SortResult sort(List<Restaurant> data) {
        List<Restaurant> arr = new ArrayList<>(data);
        comparisons = 0;

        long startTime = System.nanoTime();

        if (arr.size() > 1) {
            mergeSort(arr, 0, arr.size() - 1);
        }

        long endTime = System.nanoTime();

        return new SortResult(getName(), arr, endTime - startTime, comparisons);
    }

    private void mergeSort(List<Restaurant> arr, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(arr, left, mid);
        mergeSort(arr, mid + 1, right);
        merge(arr, left, mid, right);
    }

    private void merge(List<Restaurant> arr, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        List<Restaurant> leftPart = new ArrayList<>(n1);
        List<Restaurant> rightPart = new ArrayList<>(n2);

        for (int i = 0; i < n1; i++) {
            leftPart.add(arr.get(left + i));
        }
        for (int j = 0; j < n2; j++) {
            rightPart.add(arr.get(mid + 1 + j));
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < n1 && j < n2) {
            comparisons++;
            // Descending & stabil (>=): jika rating sama, elemen dari sisi kiri
            // diambil terlebih dahulu sehingga urutan asli tetap terjaga.
            if (leftPart.get(i).getRating() >= rightPart.get(j).getRating()) {
                arr.set(k, leftPart.get(i));
                i++;
            } else {
                arr.set(k, rightPart.get(j));
                j++;
            }
            k++;
        }

        while (i < n1) {
            arr.set(k, leftPart.get(i));
            i++;
            k++;
        }

        while (j < n2) {
            arr.set(k, rightPart.get(j));
            j++;
            k++;
        }
    }
}
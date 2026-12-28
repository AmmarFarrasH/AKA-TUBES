import java.util.List;

/**
 * Kelas Context pada Strategy Pattern.
 * Pemanggil cukup mengganti strategi lewat setStrategy() tanpa mengubah executeSort().
 */
public class RestaurantSorter {
    private SortStrategy strategy;

    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public SortResult executeSort(List<Restaurant> data) {
        if (strategy == null) {
            throw new IllegalStateException("Strategi pengurutan belum ditentukan.");
        }
        return strategy.sort(data);
    }
}
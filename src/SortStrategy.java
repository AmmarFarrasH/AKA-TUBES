import java.util.List;

/**
 * Kontrak bersama (Strategy Pattern) agar algoritma pengurutan
 * dapat ditukar tanpa mengubah kode pemanggil.
 */
public interface SortStrategy {
    String getName();
    SortResult sort(List<Restaurant> data);
}
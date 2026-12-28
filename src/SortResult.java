import java.util.List;

public class SortResult {
    private final String algorithmName;
    private final List<Restaurant> sortedData;
    private final long executionTimeNs;
    private final long comparisons;

    public SortResult(String algorithmName, List<Restaurant> sortedData,
                      long executionTimeNs, long comparisons) {
        this.algorithmName = algorithmName;
        this.sortedData = sortedData;
        this.executionTimeNs = executionTimeNs;
        this.comparisons = comparisons;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public List<Restaurant> getSortedData() {
        return sortedData;
    }

    public long getExecutionTimeNs() {
        return executionTimeNs;
    }

    public double getExecutionTimeMs() {
        return executionTimeNs / 1_000_000.0;
    }

    public long getComparisons() {
        return comparisons;
    }
}
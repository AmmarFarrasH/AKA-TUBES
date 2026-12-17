import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatasetLoader {

    public static List<Restaurant> loadFromCsv(String filePath) throws IOException {
        List<Restaurant> restaurants = new ArrayList<>();

        // Memakai ISO_8859_1 agar karakter non-UTF8 di dataset Zomato tidak memicu error baca
        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(filePath), StandardCharsets.ISO_8859_1)) {

            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IOException("File CSV kosong: " + filePath);
            }

            // Hapus BOM UTF-8 bila ada di awal file
            if (headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }

            List<String> headers = parseCsvLine(headerLine);
            int nameIdx = findColumnIndex(headers, "restaurant name");
            int cityIdx = findColumnIndex(headers, "city");
            int cuisinesIdx = findColumnIndex(headers, "cuisines");
            int ratingIdx = findColumnIndex(headers, "aggregate rating");

            if (nameIdx == -1 || cityIdx == -1 || cuisinesIdx == -1 || ratingIdx == -1) {
                throw new IOException("Kolom wajib tidak ditemukan. Header terbaca: " + headers);
            }

            int maxIdx = Math.max(Math.max(nameIdx, cityIdx), Math.max(cuisinesIdx, ratingIdx));

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> fields = parseCsvLine(line);
                if (fields.size() <= maxIdx) {
                    continue;
                }

                String name = fields.get(nameIdx).trim();
                String city = fields.get(cityIdx).trim();
                String cuisines = fields.get(cuisinesIdx).trim();
                String rawRating = fields.get(ratingIdx).trim();

                // Keputusan final (3.3): semua data termasuk rating 0 tetap diikutkan.
                // Nilai rating kosong/tidak terbaca diperlakukan sebagai 0.0.
                double rating = 0.0;
                if (!rawRating.isEmpty()) {
                    try {
                        rating = Double.parseDouble(rawRating);
                    } catch (NumberFormatException ignored) {
                        rating = 0.0;
                    }
                }

                if (cuisines.isEmpty()) {
                    cuisines = "-";
                }

                restaurants.add(new Restaurant(name, city, cuisines, rating));
            }
        }

        return restaurants;
    }

    private static int findColumnIndex(List<String> headers, String target) {
        for (int i = 0; i < headers.size(); i++) {
            String normalized = headers.get(i).trim().toLowerCase(Locale.ROOT);
            if (normalized.equals(target)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Parser CSV manual yang mendukung tanda kutip ganda (") sehingga koma
     * di dalam kolom Cuisines atau nama restoran tidak memecah kolom.
     */
    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
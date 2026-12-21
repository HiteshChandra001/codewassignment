package demo.search;

import java.util.Locale;
import java.util.Set;

record SearchQuery(String prefix, String category, int page, int size) {
    private static final Set<String> CATEGORIES = Set.of("TOOLS", "OFFICE", "ELECTRONICS");

    static SearchQuery of(String q, String category, int page, int size) {
        String prefix = q.trim().toLowerCase(Locale.ROOT);
        String cat = category.trim();
        require(q.trim().length() <= 80, "q must be at most 80 characters");
        require(cat.isEmpty() || CATEGORIES.contains(cat), "unknown category");
        require(page >= 0 && page <= 1000, "page must be 0 to 1000");
        require(size >= 1 && size <= 100, "size must be 1 to 100");
        return new SearchQuery(prefix, cat, page, size);
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }
}

package demo.search;

import com.mongodb.client.model.Indexes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
class Seeder implements CommandLineRunner {
    private static final String[] CATEGORIES = {"TOOLS", "OFFICE", "ELECTRONICS"};
    private final MongoTemplate mongo;

    Seeder(MongoTemplate mongo) { this.mongo = mongo; }

    @Override
    public void run(String... args) {
        var collection = mongo.getCollection("products");
        collection.createIndex(Indexes.ascending("active", "nameKey", "_id"));
        collection.createIndex(Indexes.ascending("active", "category", "nameKey", "_id"));
        if (collection.countDocuments() > 0) return;

        List<Product> all = new ArrayList<>(List.of(
                product("FIX-001", "Alpha Drill", "TOOLS", 10000, true),
                product("FIX-002", "Alpha Drill", "TOOLS", 12000, true),
                product("FIX-003", "Alpha Driver", "TOOLS", 9000, true),
                product("FIX-004", "Alpha Hidden", "TOOLS", 8000, false),
                product("FIX-005", "A+B Adapter", "ELECTRONICS", 1500, true),
                product("FIX-006", "AB Adapter", "ELECTRONICS", 1400, true),
                product("FIX-007", "Alpha Notebook", "OFFICE", 500, true)));
        for (int i = 1; i <= 50_000; i++) {
            all.add(product("GEN-%05d".formatted(i), "Item %05d".formatted(i),
                    CATEGORIES[i % 3], 100 + i % 5000, true));
        }
        for (int from = 0; from < all.size(); from += 5000) {
            mongo.insert(all.subList(from, Math.min(from + 5000, all.size())), Product.class);
        }
    }

    private static Product product(String id, String name, String category, int cents, boolean active) {
        return new Product(id, name, name.toLowerCase(Locale.ROOT), category, cents, active);
    }
}

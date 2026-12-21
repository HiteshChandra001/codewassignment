package demo.search;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
class SearchController {
    record Item(String id, String name, String category, int priceCents) {}
    record Result(List<Item> items, int page, int size, long total, long totalPages) {}

    private final MongoTemplate mongo;

    SearchController(MongoTemplate mongo) { this.mongo = mongo; }

    @GetMapping("/api/products/search")
    Result search(@RequestParam(defaultValue = "") String q,
                  @RequestParam(defaultValue = "") String category,
                  @RequestParam(defaultValue = "0") int page,
                  @RequestParam(defaultValue = "20") int size) {
        SearchQuery s = SearchQuery.of(q, category, page, size);
        Criteria where = Criteria.where("active").is(true);
        if (!s.category().isEmpty()) where.and("category").is(s.category());
        // Literal prefix as an index range: user input never becomes a regex.
        if (!s.prefix().isEmpty()) {
            where.and("nameKey").gte(s.prefix()).lt(s.prefix() + Character.toString(0x10FFFF));
        }
        long total = mongo.count(new Query(where), Product.class);
        Query paged = new Query(where)
                .with(Sort.by("nameKey", "_id"))
                .skip((long) s.page() * s.size())
                .limit(s.size());
        List<Item> items = mongo.find(paged, Product.class).stream()
                .map(p -> new Item(p.id(), p.name(), p.category(), p.priceCents()))
                .toList();
        return new Result(items, s.page(), s.size(), total, (total + s.size() - 1) / s.size());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, String> invalid(IllegalArgumentException e) {
        return Map.of("message", e.getMessage());
    }
}

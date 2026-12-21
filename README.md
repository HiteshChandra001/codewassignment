# Product search

Spring Boot + MongoDB API with a React search page. Covers the search requirements only.

## Run
Needs JDK 21, Maven 3.9+, Node 22 and MongoDB.

    docker compose up -d
    cd backend && mvn spring-boot:run     # :8080, seeds 50,007 products on first run
    cd frontend && npm install && npm run dev   # second terminal, http://localhost:5173

Tests (Docker must be running): `cd backend && mvn test`

## Choices
- Prefix search is an index range on `nameKey`, so input is never treated as a regex.
- Indexes: `active,nameKey,_id` and `active,category,nameKey,_id` match the filter and sort.
- Skip/limit paging, capped at page 1000. The exact count is a second query.

## Not done
Login, authorization, admin actions, deployment, browser tests and performance measurements.
The search endpoint is therefore unauthenticated. Seed data is my own apart from the spec's named fixtures.

## AI use and checks
Claude wrote the first version of the code and this README.
My checks: the frontend production build succeeded. The Java code was not compiled or run.
My checks: TODO

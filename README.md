# Bookstore API — Spring Boot Interview Prep

A small Bookstore REST API built to refresh the parts of Spring Boot that
actually come up in Java interviews: layered architecture, DTOs, validation,
exception handling, pagination, transactions, and the testing pyramid.
Java 21, Spring Boot 3.3, Maven, Lombok, H2 (in-memory — zero setup).

## Run it

```bash
mvn spring-boot:run
```

Then:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **H2 console:** http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:bookstore`, user `sa`, no password)
- **Health:** http://localhost:8080/actuator/health

The app seeds 2 authors and 3 books on startup (see `src/main/resources/data.sql`).

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/books` | List books, paginated (`?page=0&size=10&sort=title,asc`) |
| GET | `/api/books?title=clean` | Search books by title (case-insensitive) |
| GET | `/api/books?authorId=1` | List books by one author |
| GET | `/api/books/{id}` | One book |
| POST | `/api/books` | Create a book → `201 Created` + `Location` header |
| PUT | `/api/books/{id}` | Full replace of a book |
| DELETE | `/api/books/{id}` | Delete → `204 No Content` |
| GET/POST/PUT/DELETE | `/api/authors...` | Same shape for authors |

## Streams demo endpoints — `/api/streams`

Read-only endpoints that each run one Stream pipeline over the seeded
books, for the Stream operations EPAM interviews test most. The pipeline
for each endpoint lives in `StreamDemoService` — hit the endpoint, read
the JSON, then open the service and trace the pipeline that produced it.

| Method | Path | Stream operations |
|--------|------|-------------------|
| GET | `/api/streams/books/titles` | `map` |
| GET | `/api/streams/books/expensive?minPrice=40` | `filter` + `map` |
| GET | `/api/streams/books/sorted-by-price?descending=true` | `sorted` (reversed) |
| GET | `/api/streams/books/grouped-by-author` | `groupingBy` + `mapping` |
| GET | `/api/streams/books/count-by-author` | `groupingBy` + `counting` |
| GET | `/api/streams/books/most-expensive` | `max` |
| GET | `/api/streams/books/cheapest` | `min` |
| GET | `/api/streams/books/second-most-expensive` | `sorted` + `skip` + `findFirst` (the "second largest" pattern) |
| GET | `/api/streams/books/total-price` | `map` + `reduce` |
| GET | `/api/streams/books/price-stats` | `summarizingDouble` (count, sum, min, avg, max) |
| GET | `/api/streams/books/titles-joined` | `map` + `joining` |
| GET | `/api/streams/books/partitioned?threshold=40` | `partitioningBy` |
| GET | `/api/streams/books/distinct-authors` | `map` + `distinct` |
| GET | `/api/streams/books/any-expensive?minPrice=45` | `anyMatch` |
| GET | `/api/streams/books/all-expensive?minPrice=30` | `allMatch` |
| GET | `/api/streams/books/first-by-title?prefix=C` | `filter` + `findFirst` |
| GET | `/api/streams/books/words` | `flatMap` (words in titles, distinct, sorted) |
| GET | `/api/streams/books/top?n=2` | `sorted` + `limit` |

```bash
# Second most expensive book — the "second largest" pattern
curl http://localhost:8080/api/streams/books/second-most-expensive

# Books grouped by author, and the count per author
curl http://localhost:8080/api/streams/books/grouped-by-author
curl http://localhost:8080/api/streams/books/count-by-author

# Price statistics in one pass
curl http://localhost:8080/api/streams/books/price-stats

# flatMap: every word in every title
curl http://localhost:8080/api/streams/books/words
```

## Concurrency demo endpoints — `/api/concurrency`

Multithreading where it belongs: a bounded async pool, CompletableFuture
composition, and a lock-free counter. See `AsyncConfig`,
`AsyncReportService`, `BookViewCounter`, and `ThreadSafeSingleton`.

| Method | Path | What it shows |
|--------|------|---------------|
| GET | `/api/concurrency/dashboard` | 4 independent reads run in parallel (`supplyAsync` + `allOf`), combined into one response |
| GET | `/api/concurrency/price-stats` | `@Async` price statistics on the bounded pool |
| POST | `/api/concurrency/books/{id}/view` | Thread-safe view counter increment (ConcurrentHashMap + AtomicLong) |
| GET | `/api/concurrency/books/{id}/views` | View count for one book |
| GET | `/api/concurrency/books/views` | Snapshot of all view counts |
| GET | `/api/streams/books/words-parallel` | Same word pipeline as `/books/words`, run with `parallelStream` |

```bash
# Dashboard: 4 reads in parallel, one response
curl http://localhost:8080/api/concurrency/dashboard

# Thread-safe counter: hit it 3 times, watch the count climb
curl -X POST http://localhost:8080/api/concurrency/books/1/view
curl http://localhost:8080/api/concurrency/books/1/views
```

## Pricing demo endpoints — `/api/pricing`

Abstract class + interface, as a discount engine. `DiscountPolicy` is
the interface (the contract: code + `apply(unitPrice, quantity)`),
`AbstractDiscountPolicy` is the abstract class (the Template Method:
`apply` is final — validate, subtotal, subtract — and each subclass
only defines `discountAmount`, plus the shared percentage maths).
Three policies ship as `@Component`s, and `PricingService` injects
them all as `List<DiscountPolicy>`, so a new discount is one new
class, never a change to the service.

| Method | Path | What it shows |
|--------|------|---------------|
| GET | `/api/pricing/quote?bookId=1&quantity=2&discountCode=STUDENT` | Price a purchase with a discount |
| GET | `/api/pricing/discounts` | Every discount code, with a description |

Discount codes: `NONE` (full price), `STUDENT` (10% off, any
quantity), `BULK` (15% off when buying 5 or more). An unknown code
is a 400, an unknown book is a 404, quantity must be positive.

```bash
# 2 x Clean Code (42.99) with the student discount: total 77.38
curl "http://localhost:8080/api/pricing/quote?bookId=1&quantity=2&discountCode=STUDENT"

# 5 x Clean Code with the bulk discount: total 182.71
curl "http://localhost:8080/api/pricing/quote?bookId=1&quantity=5&discountCode=BULK"

# List the discount codes
curl http://localhost:8080/api/pricing/discounts

# Unknown code -> 400
curl "http://localhost:8080/api/pricing/quote?bookId=1&quantity=1&discountCode=VIP"
```

## Try it with curl

```bash
# List books (page 0, 2 per page, sorted by title)
curl "http://localhost:8080/api/books?page=0&size=2&sort=title,asc"

# Search by title
curl "http://localhost:8080/api/books?title=clean"

# Create a book (author 1 exists in the seed data)
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Refactoring","isbn":"9780134757599","price":47.99,"publishedDate":"2018-11-19","authorId":1}'

# Validation failure — blank title, negative price, missing authorId
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"","isbn":"123","price":-5}'

# Not found
curl http://localhost:8080/api/books/999

# Create an author
curl -X POST http://localhost:8080/api/authors \
  -H "Content-Type: application/json" \
  -d '{"name":"Martin Fowler","email":"martin.fowler@example.com","bio":"Author of Refactoring."}'
```

## Run the tests

```bash
mvn clean verify
```

Three test layers: `BookServiceTest` (Mockito unit test), `BookControllerTest`
(`@WebMvcTest` + MockMvc), `BookRepositoryTest` (`@DataJpaTest` against H2).
`StreamDemoServiceTest` covers every Streams pipeline with the seed data,
so the expected values are the same ones the live `/api/streams` endpoints return.
`PricingServiceTest` covers the discount policies with hand-computed
expected values (e.g. 2 × 42.99 with STUDENT = 77.38), so a rounding
mistake in the abstract class fails the test, not production.

## Interview concepts this project demonstrates

- **Constructor injection** — final fields + Lombok `@RequiredArgsConstructor`; no field `@Autowired`, so dependencies are explicit and mockable.
- **Layered architecture** — controller → service → repository; each layer has one job, and the web layer never touches the database.
- **Service interface + Impl** — every service is an interface (`BookService`, `AuthorService`, `PricingService`, `StreamDemoService`, `AsyncReportService`) with one implementation in `service/impl` (`BookServiceImpl`, …). Controllers inject the interface, tests instantiate the Impl. Why: callers code to the contract (swappable implementation, trivial Mockito mocks), and Spring's `@Transactional`/`@Async` proxies are built around the interface. `@Transactional` lives on the Impl, not the interface — an annotation on an interface method is honoured by a JDK proxy but ignored by a CGLIB proxy on the concrete class. `findBookOrThrow` / `findAuthorOrThrow` stay private helpers in the Impls: they return JPA entities, and the interface only ever exposes DTOs.
- **DTO vs entity** — request/response records are the API contract; entities are never exposed, so internal fields and lazy proxies never leak into JSON.
- **Bean Validation** — `@NotBlank`, `@Email`, `@Positive`, `@Size` on request DTOs, triggered by `@Valid`; failures return a field→message map.
- **Global exception handling** — `@RestControllerAdvice` maps domain exceptions to 404/409, validation to 400, everything else to 500, all in one consistent `ApiError` JSON shape.
- **Pagination & sorting** — Spring Data `Pageable` passed straight from `?page&size&sort` into a derived query; `Page` serialises with `totalElements`/`totalPages`.
- **@Transactional boundaries** — class-level `readOnly = true` on services, `@Transactional` on writes; dirty checking means an update needs no explicit `save()`.
- **Derived queries** — `existsByIsbn`, `findByTitleContainingIgnoreCase`, `findByAuthorId` are parsed from method names; no SQL written.
- **Lombok** — `@Getter/@Setter/@Builder` on entities, `@Slf4j` for logging, `@RequiredArgsConstructor` for injection; `@Data` deliberately avoided on entities (equals/hashCode over lazy fields is a trap).
- **Profiles & config** — everything externalised in `application.yml` (port, datasource, JPA, Actuator, springdoc); swap the datasource for a real DB by changing config, not code.
- **Testing pyramid** — Mockito unit tests for services, `@WebMvcTest` + MockMvc for the web slice, `@DataJpaTest` for repositories against a real (in-memory) DB.
- **Actuator** — `/actuator/health` and `/actuator/info` exposed for ops/monitoring questions.
- **OpenAPI / Swagger UI** — springdoc generates interactive docs from the controllers; the `OpenApiConfig` bean only supplies metadata.
- **PUT vs PATCH** — PUT is a full replace (documented in `BookService`); a partial update would be a separate PATCH endpoint with its own DTO.
- **Streams** — `StreamDemoService` is one pipeline per operation over the same data: `filter`/`map`/`sorted`, `groupingBy` + `counting`/`mapping`, `max`/`min`, `sorted` + `skip` + `findFirst` (the "second largest" pattern), `reduce`, `summarizingDouble`, `joining`, `partitioningBy`, `distinct`, `anyMatch`/`allMatch`, `findFirst`, `flatMap`, `limit`. Pipelines are lazy — nothing runs until a terminal operation; short-circuiting terminals (`findFirst`, `anyMatch`, `limit`) can stop early.
- **Multithreading** — `AsyncConfig` defines a bounded `ThreadPoolTaskExecutor` (never the default `SimpleAsyncTaskExecutor`: unbounded, one thread per task); `AsyncReportService` composes four reads with `CompletableFuture.supplyAsync(..., taskExecutor)` + `allOf`, and shows `@Async` on a method called through the proxy — calling an `@Async` method from inside the same class bypasses the proxy and runs synchronously. `BookViewCounter` is lock-free (`ConcurrentHashMap` + `AtomicLong`, `computeIfAbsent`). `ThreadSafeSingleton` is double-checked locking with `volatile` (and notes the enum and static-holder forms). Parallel streams are demonstrated with an honest caveat: only for large, CPU-bound, splittable work — with 3 books the overhead makes it slower, and blocking I/O on the common ForkJoinPool starves it.
- **Abstract class & interface** — `DiscountPolicy` is the interface (the contract: `getCode()` + `apply(unitPrice, quantity)`), `AbstractDiscountPolicy` is the abstract class (Template Method: `apply` is final — validate, subtotal, subtract — and each subclass only defines the `discountAmount` hook, plus shared percentage maths). `NoDiscountPolicy` / `StudentDiscountPolicy` / `BulkDiscountPolicy` are the three concrete strategies, each a `@Component`; `PricingService` injects them all as `List<DiscountPolicy>` and picks one by code, so adding a discount is one new class (Open/Closed Principle). The interview answer: an interface is a pure contract (what), an abstract class is shared behaviour plus state (how, partially); a class can implement many interfaces but extend only one abstract class, which is why the type the service depends on is the interface.

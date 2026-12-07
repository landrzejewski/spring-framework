package pl.training.shop.payments.adapters.persistence.mongo;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.logging.Logger;

import static java.time.temporal.ChronoUnit.HOURS;
import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;
import static org.springframework.data.mongodb.core.query.Criteria.where;

// Przegląd możliwości Spring Data MongoDB - repozytoria oraz MongoTemplate, wyniki są wypisywane w logach.
@Order(2)
@Component
public class MongoExamples implements ApplicationRunner {

    private static final Logger log = Logger.getLogger(MongoExamples.class.getName());
    private static final Instant START = Instant.parse("2026-01-01T10:00:00Z");

    private final MongoPaymentRepository repository;
    private final MongoTemplate mongoTemplate;

    public MongoExamples(MongoPaymentRepository repository, MongoTemplate mongoTemplate) {
        this.repository = repository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        initDatabase();
        derivedQueries();
        annotatedQueries();
        mongoTemplate();
        indexes();
    }

    private void initDatabase() {
        repository.deleteAll();
        repository.saveAll(List.of(
                payment("m1", 100, "PLN", "STARTED", 0),
                payment("m2", 250, "PLN", "COMPLETED", 1),
                payment("m3", 400, "EUR", "COMPLETED", 2),
                payment("m4", 50, "USD", "STARTED", 3),
                payment("m5", 1000, "PLN", "COMPLETED", 4),
                payment("m6", 75, "EUR", "CANCELED", 5)
        ));
    }

    private void derivedQueries() {
        section("MongoDB - derived queries");
        show("value > 200", ids(repository.findByValueGreaterThanOrderByValueDesc(200)));
        show("PLN or EUR and COMPLETED", ids(repository.findByCurrencyCodeInAndStatus(List.of("PLN", "EUR"), "COMPLETED")));
        show("count STARTED", repository.countByStatus("STARTED"));
        var page = repository.findByStatus("COMPLETED", PageRequest.of(0, 2, Sort.by(DESC, PaymentDocument::getValue)));
        show("page 1/%d of COMPLETED".formatted(page.getTotalPages()), ids(page.getContent()));
        try (var payments = repository.streamByCurrencyCode("PLN")) {
            show("stream of PLN payments", payments.map(PaymentDocument::getId).toList());
        }
    }

    private void annotatedQueries() {
        section("MongoDB - @Query, @Aggregation, @Update");
        show("@Query value in range 60-400", ids(repository.findWithValueInRange(60, 400)));
        show("@Query with fields projection", repository.findCompletedWithValue(400, PageRequest.of(0, 10)).getContent().stream()
                .map(projection -> projection.getId() + ": " + projection.getValue())
                .toList());
        show("@Aggregation", repository.sumValuesByCurrency());
        show("@Update CANCELED -> ARCHIVED, modified", repository.findAndSetStatusByStatus("CANCELED", "ARCHIVED"));
    }

    private void mongoTemplate() {
        section("MongoDB - MongoTemplate");
        // Query + Criteria - typowane ścieżki (Spring Data 4) lub nazwy pól
        var query = new Query(where(PaymentDocument::getCurrencyCode).is("PLN").and(PaymentDocument::getValue).gt(100))
                .with(Sort.by(DESC, PaymentDocument::getValue))
                .limit(2);
        show("find (PLN, value > 100, top 2)", ids(mongoTemplate.find(query, PaymentDocument.class)));
        // Update - operacje atomowe na dokumentach ($inc, $set, ...) bez ich wcześniejszego pobierania
        var result = mongoTemplate.updateMulti(
                new Query(where(PaymentDocument::getStatus).is("STARTED")),
                new Update().inc(PaymentDocument::getValue, 10).set(PaymentDocument::getStatus, "PENDING"),
                PaymentDocument.class);
        show("updateMulti STARTED -> PENDING (+10), modified", result.getModifiedCount());
        // Aggregation API - potok agregacji budowany w Javie (alternatywa dla @Aggregation)
        var aggregation = newAggregation(
                match(where(PaymentDocument::getStatus).ne("ARCHIVED")),
                group("currencyCode").sum("value").as("total").count().as("count"),
                project("total", "count").and("currencyCode").previousOperation(),
                sort(DESC, "total")
        );
        show("aggregation API (without ARCHIVED)", mongoTemplate.aggregate(aggregation, PaymentDocument.class, CurrencyTotal.class).getMappedResults());
    }

    private void indexes() {
        section("MongoDB - indexes");
        show("indexes of payments collection", mongoTemplate.indexOps(PaymentDocument.class).getIndexInfo().stream()
                .map(IndexInfo::getName)
                .toList());
    }

    private PaymentDocument payment(String id, double value, String currencyCode, String status, int hours) {
        var payment = new PaymentDocument();
        payment.setId(id);
        payment.setValue(value);
        payment.setCurrencyCode(currencyCode);
        payment.setStatus(status);
        payment.setTimestamp(START.plus(hours, HOURS));
        return payment;
    }

    private List<String> ids(List<PaymentDocument> payments) {
        return payments.stream()
                .map(payment -> payment.getId() + "(" + payment.getValue() + " " + payment.getCurrencyCode() + ", " + payment.getStatus() + ")")
                .toList();
    }

    private void section(String title) {
        log.info("========== " + title + " ==========");
    }

    private void show(String description, Object result) {
        log.info(description + " -> " + result);
    }

}

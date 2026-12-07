package pl.training.shop.payments.adapters.persistence.jpa;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.domain.UpdateSpecification;
import org.springframework.data.support.WindowIterator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.stream.Collectors.toCollection;
import static org.springframework.data.domain.Sort.Direction.DESC;
import static pl.training.shop.payments.adapters.persistence.jpa.PaymentSpecifications.*;
import static pl.training.shop.payments.adapters.persistence.jpa.SearchCriteria.Matcher.EQUAL;
import static pl.training.shop.payments.adapters.persistence.jpa.SearchCriteria.Matcher.START_WITH;

// Przegląd możliwości Spring Data JPA - każda metoda to osobny temat, wyniki są wypisywane w logach.
// Przykłady uruchamiają się przy starcie aplikacji, pojedyncze sekcje można zakomentować w metodzie run.
@Order(1)
@Component
public class JpaExamples implements ApplicationRunner {

    private static final Logger log = Logger.getLogger(JpaExamples.class.getName());
    private static final Instant START = Instant.parse("2026-01-01T10:00:00Z");

    private final JpaPaymentRepository repository;
    private final TransactionTemplate transactionTemplate;

    public JpaExamples(JpaPaymentRepository repository, TransactionTemplate transactionTemplate) {
        this.repository = repository;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initDatabase();
        derivedQueries();
        sortingPagingAndLimiting();
        scrolling();
        projections();
        annotatedQueries();
        queryByExample();
        specifications();
        auditingAndOptimisticLocking();
        domainEvents();
        bulkOperations();
    }

    private void initDatabase() {
        repository.deleteAll();
        repository.saveAll(List.of(
                payment("p1", 100, "PLN", "STARTED", 0),
                payment("p2", 250, "PLN", "COMPLETED", 1),
                payment("p3", 400, "EUR", "COMPLETED", 2, "card: VISA", "country: DE"),
                payment("p4", 50, "USD", "STARTED", 3),
                payment("p5", 1000, "PLN", "COMPLETED", 4, "card: MASTERCARD"),
                payment("p6", 75, "EUR", "CANCELED", 5)
        ));
    }

    private void derivedQueries() {
        section("Derived queries");
        show("PLN with value >= 200", repository.findByCurrencyCodeAndValueGreaterThanEqual("PLN", 200));
        show("value between 60 and 400", repository.findByValueBetweenOrderByValueDesc(60, 400));
        show("status in (STARTED, CANCELED)", repository.findByStatusIn(List.of("STARTED", "CANCELED")));
        show("currency 'eur' (ignore case)", repository.findByCurrencyCodeIgnoreCase("eur"));
        show("created after 12:00", repository.findByTimestampAfter(START.plus(2, HOURS)));
        show("latest completed", repository.findFirstByStatusOrderByTimestampDesc("COMPLETED"));
        show("top 3 by value", repository.findTop3ByOrderByValueDesc());
        show("count completed", repository.countByStatus("COMPLETED"));
        show("exists USD", repository.existsByCurrencyCode("USD"));
        show("named query from custom fragment (JpaPaymentRepositoryImpl)", repository.findByCurrencyCode("EUR"));
    }

    private void sortingPagingAndLimiting() {
        section("Sorting, paging and limiting");
        // Sort - nazwy właściwości lub typowane ścieżki (Spring Data 4: referencje do metod, bezpieczne przy refaktoryzacji)
        var byValueDesc = Sort.by(DESC, PaymentEntity::getValue);
        var byStatusAndValue = Sort.by(PaymentEntity::getStatus).and(Sort.by("value").descending());
        show("all sorted by status and value desc", repository.findAll(byStatusAndValue));
        show("2 most expensive PLN payments (Sort + Limit)", repository.findAllByCurrencyCode("PLN", byValueDesc, Limit.of(2)));
        // Page - zawartość strony + informacje o wszystkich wynikach (dodatkowe zapytanie count)
        var page = repository.findAll(PageRequest.of(0, 4, byValueDesc));
        show("page %d/%d, total elements: %d".formatted(page.getNumber() + 1, page.getTotalPages(), page.getTotalElements()), page.getContent());
        // Slice - bez zapytania count, tylko informacja czy istnieje kolejny fragment
        var slice = repository.searchByStatus("COMPLETED", PageRequest.of(0, 2, Sort.by("timestamp")));
        show("slice, has next: " + slice.hasNext(), slice.getContent());
        // zapytanie z blokadą pesymistyczną (select ... for update) wymaga aktywnej transakcji
        transactionTemplate.executeWithoutResult(status ->
                show("pessimistic lock", repository.findByStatus("STARTED", PageRequest.of(0, 10)).getContent()));
    }

    private void scrolling() {
        section("Scrolling (keyset)");
        // keyset - kolejne "okna" wyznaczane przez wartości ostatniego elementu (where timestamp > ...), zamiast offset
        var window = repository.findFirst2ByStatusOrderByTimestampAsc("COMPLETED", ScrollPosition.keyset());
        show("first window, has next: " + window.hasNext(), window.getContent());
        if (window.hasNext()) {
            var nextWindow = repository.findFirst2ByStatusOrderByTimestampAsc("COMPLETED", window.positionAt(window.size() - 1));
            show("next window, has next: " + nextWindow.hasNext(), nextWindow.getContent());
        }
        // WindowIterator - iterowanie po wszystkich elementach, kolejne okna pobierane w miarę potrzeby
        var iterator = WindowIterator.of(position -> repository.findFirst2ByStatusOrderByTimestampAsc("COMPLETED", position))
                .startingAt(ScrollPosition.keyset());
        iterator.forEachRemaining(payment -> show("window iterator", payment.getId()));
    }

    private void projections() {
        section("Projections");
        show("DTO (record)", repository.findByStatusOrderByValueDesc("COMPLETED"));
        show("dynamic - closed interface", repository.findByCurrencyCodeOrderByValueDesc("PLN", PaymentAmount.class).stream()
                .map(PaymentAmount::getFormatted)
                .toList());
        show("dynamic - DTO", repository.findByCurrencyCodeOrderByValueDesc("PLN", PaymentSummary.class));
        show("dynamic - entity", repository.findByCurrencyCodeOrderByValueDesc("PLN", PaymentEntity.class));
        show("constructor expression (JPQL)", repository.findAllAsPaymentView());
        show("aggregation (JPQL group by)", repository.sumValuesByCurrency());
        // Stream - wyniki pobierane stopniowo z kursora, wymaga transakcji i zamknięcia strumienia
        transactionTemplate.executeWithoutResult(status -> {
            try (var projections = repository.findAllAsProjection()) {
                show("open interface (SpEL) as stream", projections.map(projection -> projection.getId() + ": " + projection.getValue()).toList());
            }
        });
    }

    private void annotatedQueries() throws Exception {
        section("Annotated and native queries");
        show("JPQL with SpEL #{#entityName}", repository.findMoreExpensiveThan(300));
        show("native query with paging", repository.findByCurrencyCodeNative("PLN", PageRequest.of(0, 2)).getContent());
        // @EntityGraph - kolekcja properties pobierana od razu (dostępna także poza transakcją)
        show("entity graph", repository.findCompletedWithValue(300, PageRequest.of(0, 10)).getContent().stream()
                .map(payment -> payment.getId() + " " + payment.getProperties().stream().map(PaymentPropertyEntity::getValue).toList())
                .toList());
        // @Async - zapytanie wykonywane w innym wątku (wymaga @EnableAsync), wynik jako Future
        var future = repository.findAllAsync();
        show("async query, number of payments", future.get().size());
    }

    private void queryByExample() {
        section("Query by Example");
        var probe = new PaymentEntity();
        probe.setCurrencyCode("pln");
        probe.setStatus("COMPLETED");
        var matcher = ExampleMatcher.matching()
                .withIgnorePaths("value") // pole typu prostego zawsze ma wartość (0.0) - trzeba je pominąć
                .withIgnoreCase("currencyCode")
                .withIgnoreNullValues();
        var example = Example.of(probe, matcher);
        show("by example", repository.findAll(example, Sort.by("value")));
        show("by example - count", repository.count(example));
        // fluent API - projekcja, sortowanie i sposób pobrania wyniku
        show("by example - fluent API", repository.findBy(example, query -> query
                .as(PaymentAmount.class)
                .sortBy(Sort.by(DESC, "value"))
                .firstValue()
                .getFormatted()));
    }

    private void specifications() {
        section("Specifications");
        var specification = hasStatus("COMPLETED")
                .and(valueGreaterThanOrEqual(300))
                .or(hasCurrency("USD"));
        show("(COMPLETED and value >= 300) or USD", repository.findAll(specification, Sort.by("value")));
        show("not COMPLETED", repository.findAll(Specification.not(hasStatus("COMPLETED"))));
        show("with properties", repository.findAll(hasProperties()));
        show("PredicateSpecification: PLN and STARTED", repository.findAll(PredicateSpecification.allOf(hasCurrency("PLN"), withStatus("STARTED"))));
        show("count EUR", repository.count(hasCurrency("EUR")));
        show("exists USD and COMPLETED", repository.exists(hasCurrency("USD").and(withStatus("COMPLETED"))));
        // fluent API - projekcja, sortowanie i stronicowanie w jednym wywołaniu
        var page = repository.findBy(hasStatus("COMPLETED"), query -> query
                .as(PaymentAmount.class)
                .sortBy(Sort.by(DESC, PaymentEntity::getValue))
                .page(PageRequest.of(0, 2)));
        show("fluent API, total: " + page.getTotalElements(), page.getContent().stream().map(PaymentAmount::getFormatted).toList());
        // warunki budowane dynamicznie z kryteriów wyszukiwania (np. pól formularza)
        var searchSpecification = new CardSpecification(Set.of(
                new SearchCriteria("currencyCode", "PL", START_WITH),
                new SearchCriteria("status", "COMPLETED", EQUAL)
        ));
        show("dynamic criteria (CardSpecification)", repository.findAll(searchSpecification));
    }

    private void auditingAndOptimisticLocking() {
        section("Auditing and optimistic locking");
        var payment = repository.findById("p1").orElseThrow();
        show("audit fields", "createdBy: %s, createdAt: %s, updatedAt: %s, version: %d"
                .formatted(payment.getCreatedBy(), payment.getCreatedAt(), payment.getUpdatedAt(), payment.getVersion()));
        // dwie niezależne kopie tego samego wiersza (np. dwóch użytkowników edytuje te same dane)
        var firstCopy = repository.findById("p1").orElseThrow();
        var secondCopy = repository.findById("p1").orElseThrow();
        firstCopy.setValue(110);
        var updatedPayment = repository.save(firstCopy);
        show("after update", "value: %s, version: %d, updatedAt: %s"
                .formatted(updatedPayment.getValue(), updatedPayment.getVersion(), updatedPayment.getUpdatedAt()));
        secondCopy.setValue(120);
        try {
            repository.save(secondCopy); // zapis kopii z nieaktualną wersją
        } catch (OptimisticLockingFailureException exception) {
            show("concurrent modification detected", exception.getClass().getSimpleName());
        }
    }

    private void domainEvents() {
        section("Domain events");
        transactionTemplate.executeWithoutResult(status -> {
            var payment = repository.findById("p4").orElseThrow();
            payment.complete();       // rejestracja zdarzenia PaymentCompletedEvent
            repository.save(payment); // publikacja zarejestrowanych zdarzeń
            log.info("Payment p4 saved, transaction is not committed yet");
        }); // PaymentEventsListener obsłuży zdarzenie po zatwierdzeniu transakcji
    }

    private void bulkOperations() {
        section("Bulk operations");
        // @Modifying - zapytanie JPQL update/delete wykonywane bezpośrednio w bazie (z pominięciem kontekstu utrwalania)
        repository.applyFee(5);
        show("after applyFee(5)", repository.findAll(Sort.by("id")).stream()
                .map(payment -> payment.getId() + "=" + payment.getValue())
                .toList());
        // UpdateSpecification (Spring Data JPA 4) - masowa aktualizacja zbudowana z Criteria API
        var expiredCount = repository.update(UpdateSpecification.<PaymentEntity>update((root, update, builder) -> update.set("status", "EXPIRED"))
                .where(withStatus("STARTED").and(createdBefore(START.plus(1, HOURS)))));
        show("expired (UpdateSpecification)", expiredCount);
        // DeleteSpecification/PredicateSpecification - masowe usuwanie bez ładowania encji
        show("deleted expired (PredicateSpecification)", repository.delete(withStatus("EXPIRED")));
        show("deleted canceled (derived delete)", repository.deleteByStatus("CANCELED"));
        show("remaining payments", repository.count());
    }

    private PaymentEntity payment(String id, double value, String currencyCode, String status, int hours, String... properties) {
        var payment = new PaymentEntity();
        payment.setId(id);
        payment.setValue(value);
        payment.setCurrencyCode(currencyCode);
        payment.setStatus(status);
        payment.setTimestamp(START.plus(hours, HOURS));
        payment.setProperties(Arrays.stream(properties)
                .map(this::property)
                .collect(toCollection(ArrayList::new))); // kolekcja modyfikowalna - Hibernate opakowuje ją własną implementacją
        return payment;
    }

    private PaymentPropertyEntity property(String value) {
        var property = new PaymentPropertyEntity();
        property.setValue(value);
        return property;
    }

    private void section(String title) {
        log.info("========== " + title + " ==========");
    }

    private void show(String description, Object result) {
        log.info(description + " -> " + result);
    }

}

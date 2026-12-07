package pl.training.shop.payments.adapters.persistence.mongo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public interface MongoPaymentRepository extends MongoRepository<PaymentDocument, String> {

    Page<PaymentDocument> findByStatus(String status, Pageable pageable);

    @Query(value = "{value: {$eq: ?0}}", fields = "{_id: 1, value: 1, currencyCode: 1}")
    Page<PaymentProjection> findCompletedWithValue(/*@Param("value")*/ double value, Pageable pageable);

    // ===== Zapytania wyprowadzane z nazwy metody - ta sama konwencja co w Spring Data JPA =====

    List<PaymentDocument> findByValueGreaterThanOrderByValueDesc(double value);

    List<PaymentDocument> findByCurrencyCodeInAndStatus(Collection<String> currencyCodes, String status);

    long countByStatus(String status);

    // Stream - dokumenty pobierane stopniowo z kursora MongoDB (strumień trzeba zamknąć)
    Stream<PaymentDocument> streamByCurrencyCode(String currencyCode);

    // ===== Zapytania w składni MongoDB =====

    // @Query - filtr w formacie JSON, ?0, ?1 - kolejne parametry metody, sort - kolejność wyników
    @Query(value = "{ 'value': { $gte: ?0, $lte: ?1 } }", sort = "{ 'value': -1 }")
    List<PaymentDocument> findWithValueInRange(double from, double to);

    // @Aggregation - potok agregacji (pipeline), wynik mapowany na rekord
    @Aggregation(pipeline = {
            "{ $group: { _id: '$currencyCode', total: { $sum: '$value' }, count: { $sum: 1 } } }",
            "{ $project: { _id: 0, currencyCode: '$_id', total: 1, count: 1 } }",
            "{ $sort: { currencyCode: 1 } }"
    })
    List<CurrencyTotal> sumValuesByCurrency();

    // @Update - aktualizacja dokumentów wybranych przez zapytanie wyprowadzone z nazwy (ByStatus -> ?0),
    // zwraca liczbę zmodyfikowanych dokumentów
    @Update("{ '$set': { 'status': ?1 } }")
    long findAndSetStatusByStatus(String status, String newStatus);

}

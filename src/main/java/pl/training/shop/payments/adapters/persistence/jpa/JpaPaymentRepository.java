package pl.training.shop.payments.adapters.persistence.jpa;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import static org.springframework.data.jpa.repository.EntityGraph.EntityGraphType.LOAD;

public interface JpaPaymentRepository extends /*Repository<PaymentEntity, String>*/ /*CrudRepository<PaymentEntity, String>*/
        JpaRepository<PaymentEntity, String>, JpaPaymentRepositoryExtensions, JpaSpecificationExecutor<PaymentEntity> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({@QueryHint(name = "jakarta.persistence.lock.timeout", value ="5000")})
    Page<PaymentEntity> findByStatus(String status, Pageable pageable);

    @Query("select p from Payment p where p.status = :status")
    List<PaymentEntity> findAllByStatus(/*@Param("status")*/ String status);

    // LOAD - All attributes specified in entity graph will be treated as Eager, and all attribute not specified will be treated as Lazy
    // FETCH - All attributes specified in entity graph will be treated as Eager, and all attribute not specified use their default/mapped value
    // @EntityGraph(PaymentEntity.WITH_PROPERTIES)
    @EntityGraph(attributePaths = "properties", type = LOAD)
    @Query("select p from Payment p where p.status = 'COMPLETED' and p.value >= :value")
    Page<PaymentEntity> findCompletedWithValue(/*@Param("value")*/ double value, Pageable pageable);

    @Query("select new pl.training.shop.payments.adapters.persistence.jpa.PaymentView(p.id, p.status) from Payment p")
    List<PaymentView> findAllAsPaymentView();

    @Query("select p.id as id, p.value as value, p.currencyCode as currencyCode from Payment p")
    Stream<PaymentProjection> findAllAsProjection();

    @Async
    @Query("select p from Payment p")
    Future<List<PaymentEntity>> findAllAsync();

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update Payment p set p.value = p.value + :fee")
    void applyFee(double fee);

    // ===== Zapytania wyprowadzane z nazwy metody (derived queries) =====
    // Struktura: prefiks (find/read/get/query/search/stream/count/exists/delete) + opcjonalnie Distinct/First/Top
    // + "By" + warunki (And/Or, Between, LessThan, GreaterThanEqual, In, Like, StartingWith, IgnoreCase, IsNull, ...)
    // + opcjonalnie OrderBy...

    List<PaymentEntity> findByCurrencyCodeAndValueGreaterThanEqual(String currencyCode, double value);

    List<PaymentEntity> findByValueBetweenOrderByValueDesc(double from, double to);

    List<PaymentEntity> findByStatusIn(Collection<String> statuses);

    List<PaymentEntity> findByCurrencyCodeIgnoreCase(String currencyCode);

    List<PaymentEntity> findByTimestampAfter(Instant timestamp);

    Optional<PaymentEntity> findFirstByStatusOrderByTimestampDesc(String status);

    List<PaymentEntity> findTop3ByOrderByValueDesc();

    long countByStatus(String status);

    boolean existsByCurrencyCode(String currencyCode);

    // derived delete - encje są najpierw ładowane, a potem usuwane pojedynczo (działają kaskady i callbacki JPA)
    @Transactional
    long deleteByStatus(String status);

    // ===== Parametry specjalne: Sort, Limit, Pageable =====

    // Sortowanie i limit przekazywane dynamicznie w czasie wywołania
    List<PaymentEntity> findAllByCurrencyCode(String currencyCode, Sort sort, Limit limit);

    // Slice - kolejna "porcja" danych bez dodatkowego zapytania count (wie tylko, czy istnieje następna strona)
    Slice<PaymentEntity> searchByStatus(String status, Pageable pageable);

    // Window + ScrollPosition - przewijanie (keyset/offset), wydajne dla dużych zbiorów
    Window<PaymentEntity> findFirst2ByStatusOrderByTimestampAsc(String status, ScrollPosition position);

    // ===== Projekcje =====

    // projekcja DTO (rekord) w zapytaniu wyprowadzanym z nazwy metody
    List<PaymentSummary> findByStatusOrderByValueDesc(String status);

    // projekcja dynamiczna - typ wyniku (encja, interfejs, DTO) wybierany przy wywołaniu
    <T> List<T> findByCurrencyCodeOrderByValueDesc(String currencyCode, Class<T> type);

    @Query("""
            select new pl.training.shop.payments.adapters.persistence.jpa.CurrencyTotal(p.currencyCode, sum(p.value), count(p))
            from Payment p
            group by p.currencyCode
            order by p.currencyCode
            """)
    List<CurrencyTotal> sumValuesByCurrency();

    // ===== Zapytania JPQL z SpEL i zapytania natywne =====

    // #{#entityName} - nazwa encji wstawiana przez SpEL (przydatne w generycznych/bazowych repozytoriach)
    @Query("select p from #{#entityName} p where p.value > :value order by p.value desc")
    List<PaymentEntity> findMoreExpensiveThan(double value);

    // zapytanie natywne (SQL) - nazwy tabel i kolumn z bazy; dla stronicowania potrzebne jest zapytanie count
    @NativeQuery(
            value = "select * from payment where currency_code = :currencyCode",
            countQuery = "select count(*) from payment where currency_code = :currencyCode"
    )
    Page<PaymentEntity> findByCurrencyCodeNative(String currencyCode, Pageable pageable);

}
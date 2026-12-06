package pl.training.shop.payments.adapters.persistence.jpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.context.transaction.AfterTransaction;
import org.springframework.test.context.transaction.BeforeTransaction;
import org.springframework.test.jdbc.JdbcTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.context.jdbc.SqlMergeMode.MergeMode.MERGE;
import static pl.training.shop.payments.PaymentsFixtures.createEntity;
import static pl.training.shop.payments.PaymentsSqlFixtures.*;

// @DataJpaTest - "slice" ładujący wyłącznie warstwę JPA (encje, repozytoria, DataSource, TransactionManager).
// Domyślnie:
// - każdy test działa w transakcji, która po zakończeniu jest wycofywana (rollback),
// - DataSource jest zastępowany bazą wbudowaną (tu H2 in-memory) - zob. @AutoConfigureTestDatabase.
// @Sql na poziomie klasy - skrypt wykonywany przed każdą metodą testową; uruchamiany w transakcji testu,
// więc wstawione dane również zostaną wycofane.
@DataJpaTest
@Sql(PAYMENTS_SCRIPT)
class JpaPaymentRepositorySqlTest {

    @Autowired
    private JpaPaymentRepository repository;
    @Autowired
    private TestEntityManager entityManager; // nakładka na EntityManager ułatwiająca przygotowanie danych w testach
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // @BeforeTransaction / @AfterTransaction - wykonywane poza transakcją testu (przed jej rozpoczęciem / po rollbacku)
    @BeforeTransaction
    void beforeTransaction() {
        assertThat(JdbcTestUtils.countRowsInTable(jdbcTemplate, PAYMENT_TABLE)).isZero();
    }

    @AfterTransaction
    void afterTransaction() {
        // rollback wycofał zarówno dane ze skryptów @Sql, jak i zmiany wykonane w teście
        assertThat(JdbcTestUtils.countRowsInTable(jdbcTemplate, PAYMENT_TABLE)).isZero();
    }

    @Test
    void given_payments_inserted_by_sql_script_when_find_all_then_returns_all_payments() {
        assertThat(repository.findAll()).hasSize(PAYMENTS_COUNT);
    }

    @Test
    void given_payments_inserted_by_sql_script_when_find_by_status_then_returns_matching_payments() {
        var page = repository.findByStatus("COMPLETED", PageRequest.of(0, 10));
        assertThat(page.getContent())
                .extracting(PaymentEntity::getId)
                .containsExactlyInAnyOrder(COMPLETED_PLN_PAYMENT_ID, COMPLETED_EUR_PAYMENT_ID);
    }

    // @Sql na poziomie metody domyślnie ZASTĘPUJE deklaracje z poziomu klasy (MergeMode.OVERRIDE),
    // zamiast ścieżki do pliku można podać instrukcje SQL bezpośrednio (statements)
    @Sql(statements = "insert into payment (id, amount, currency_code, timestamp, status) values ('00000000-0000-0000-0000-000000000009', 50.0, 'USD', '2026-02-01 10:00:00+00:00', 'STARTED')")
    @Test
    void given_method_level_sql_when_find_all_then_class_level_script_is_not_executed() {
        assertThat(repository.findAll())
                .singleElement()
                .extracting(PaymentEntity::getCurrencyCode)
                .isEqualTo("USD");
    }

    // MergeMode.MERGE - wykonywane są skrypty z klasy i z metody (najpierw z klasy)
    @SqlMergeMode(MERGE)
    @Sql(statements = "update payment set status = 'CANCELED' where currency_code = 'EUR'")
    @Test
    void given_merged_sql_scripts_when_find_all_by_status_then_returns_updated_payment() {
        assertThat(repository.findAllByStatus("CANCELED"))
                .extracting(PaymentEntity::getId)
                .containsExactly(COMPLETED_EUR_PAYMENT_ID);
    }

    @Test
    void given_payments_when_apply_fee_then_value_of_all_payments_is_increased() {
        repository.applyFee(10);
        var total = jdbcTemplate.queryForObject("select sum(amount) from payment", Double.class);
        assertThat(total).isEqualTo(630.0);
    }

    @Test
    void given_new_payment_when_persist_then_payment_is_stored_in_database() {
        var entity = createEntity("STARTED");
        var storedEntity = entityManager.persistFlushFind(entity); // persist + flush + find (z bazy, nie z cache)
        assertThat(storedEntity).isEqualTo(entity);
        assertThat(JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, PAYMENT_TABLE, "status = 'STARTED'")).isEqualTo(2);
    }

}

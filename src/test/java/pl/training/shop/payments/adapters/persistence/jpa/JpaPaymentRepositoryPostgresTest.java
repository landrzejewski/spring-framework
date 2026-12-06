package pl.training.shop.payments.adapters.persistence.jpa;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE;
import static pl.training.shop.payments.PaymentsSqlFixtures.*;

// Test repozytorium na prawdziwej bazie PostgreSQL uruchomionej w kontenerze (Testcontainers).
// - @Testcontainers + @Container na polu statycznym: kontener startuje raz przed testami klasy i jest zatrzymywany po nich,
// - disabledWithoutDocker = true: testy są pomijane, jeśli Docker nie jest dostępny,
// - @DynamicPropertySource: "ręczne" przekazanie parametrów połączenia (alternatywa dla @ServiceConnection),
// - @AutoConfigureTestDatabase(replace = NONE): nie zastępuj DataSource bazą wbudowaną.
@DataJpaTest
@AutoConfigureTestDatabase(replace = NONE)
@Testcontainers(disabledWithoutDocker = true)
@Tag("integration")
@Sql(PAYMENTS_SCRIPT)
class JpaPaymentRepositoryPostgresTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JpaPaymentRepository repository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void given_postgres_container_when_query_version_then_returns_postgres_version() {
        var version = jdbcTemplate.queryForObject("select version()", String.class);
        assertThat(version).startsWith("PostgreSQL 19");
    }

    @Test
    void given_completed_payments_when_find_completed_with_value_then_returns_payments_with_greater_or_equal_value() {
        var page = repository.findCompletedWithValue(250, PageRequest.of(0, 10));
        assertThat(page.getContent())
                .extracting(PaymentEntity::getId)
                .containsExactly(COMPLETED_EUR_PAYMENT_ID);
    }

    @Test
    void given_payments_when_find_by_status_with_pessimistic_lock_then_returns_requested_page() {
        var page = repository.findByStatus("COMPLETED", PageRequest.of(0, 1)); // select ... for update
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(1);
    }

    @Test
    void given_payments_when_find_all_as_projection_then_returns_values_with_currency() {
        try (var projections = repository.findAllAsProjection()) { // Stream wymaga otwartej transakcji i zamknięcia
            assertThat(projections)
                    .extracting(PaymentProjection::getValue)
                    .containsExactlyInAnyOrder("100.0 PLN", "200.0 PLN", "300.0 EUR");
        }
    }

    @Test
    void given_payments_when_find_all_as_payment_view_then_returns_dto_projection() {
        assertThat(repository.findAllAsPaymentView())
                .contains(new PaymentView(STARTED_PLN_PAYMENT_ID, "STARTED"));
    }

}

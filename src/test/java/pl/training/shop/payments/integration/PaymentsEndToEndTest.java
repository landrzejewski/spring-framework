package pl.training.shop.payments.integration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import pl.training.shop.TestcontainersConfiguration;
import pl.training.shop.payments.adapters.rest.PaymentDto;
import pl.training.shop.payments.domain.PaymentIdGenerator;
import pl.training.shop.payments.ports.TimeProvider;

import java.time.Instant;
import java.util.Map;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.AFTER_TEST_METHOD;
import static org.springframework.test.context.jdbc.SqlConfig.TransactionMode.ISOLATED;
import static pl.training.shop.payments.PaymentsFixtures.PAYMENT_ID;
import static pl.training.shop.payments.PaymentsSqlFixtures.CLEANUP_SCRIPT;
import static pl.training.shop.payments.PaymentsSqlFixtures.PAYMENT_TABLE;

// Test end-to-end: aplikacja uruchomiona na prawdziwym serwerze HTTP (losowy port),
// żądania wysyłane przez RestTestClient (Spring Framework 7), baza PostgreSQL w kontenerze.
// Serwer obsługuje żądania w innych wątkach niż test, więc @Transactional w teście NIE wycofa zmian -
// dane sprzątamy skryptem @Sql wykonywanym po każdym teście (we własnej, niezależnej transakcji - ISOLATED).
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
@EnabledIfDockerAvailable
@Tag("integration")
@Sql(scripts = CLEANUP_SCRIPT, executionPhase = AFTER_TEST_METHOD, config = @SqlConfig(transactionMode = ISOLATED))
class PaymentsEndToEndTest {

    private static final String PAYMENTS_URI = "/api/payments";
    private static final Instant FIXED_TIMESTAMP = Instant.parse("2026-01-01T10:00:00Z");
    private static final Consumer<HttpHeaders> ADMIN_CREDENTIALS = headers -> headers.setBasicAuth("jan", "123");

    @Autowired
    private RestTestClient client;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // @TestBean - zastępuje bean w kontekście instancją zwróconą przez statyczną metodę fabrykującą
    // (domyślnie metoda o nazwie pola) - tu "zamrożony" czas, dzięki czemu wynik jest deterministyczny
    @TestBean
    private TimeProvider timeProvider;

    static TimeProvider timeProvider() {
        return () -> FIXED_TIMESTAMP;
    }

    // @MockitoSpyBean - prawdziwy bean opakowany przez Mockito (spy): można weryfikować wywołania
    // i nadpisywać wybrane zachowania, pozostałe metody działają normalnie
    @MockitoSpyBean
    private PaymentIdGenerator paymentIdGenerator;

    @Test
    void given_valid_payment_request_when_process_then_payment_is_stored_and_can_be_fetched() {
        willReturn(PAYMENT_ID).given(paymentIdGenerator).getNext();

        var location = client.post().uri(PAYMENTS_URI)
                .headers(ADMIN_CREDENTIALS)
                .contentType(APPLICATION_JSON)
                .body(Map.of("id", 1, "value", "1000 PLN"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(PAYMENT_ID)
                .jsonPath("$.value").isEqualTo("1010.00 PLN") // 1000 PLN + 1% opłaty
                .returnResult()
                .getResponseHeaders()
                .getLocation();

        client.get().uri(location)
                .headers(ADMIN_CREDENTIALS)
                .exchange()
                .expectStatus().isOk()
                .expectBody(PaymentDto.class)
                .value(payment -> {
                    assertThat(payment.getTimestamp()).isEqualTo(FIXED_TIMESTAMP);
                    assertThat(payment.getStatus()).isEqualTo("STARTED");
                });

        then(paymentIdGenerator).should().getNext();
        assertThat(JdbcTestUtils.countRowsInTable(jdbcTemplate, PAYMENT_TABLE)).isEqualTo(1);
    }

    @Test
    void given_missing_credentials_when_process_payment_then_returns_unauthorized() {
        client.post().uri(PAYMENTS_URI)
                .contentType(APPLICATION_JSON)
                .body(Map.of("id", 1, "value", "1000 PLN"))
                .exchange()
                .expectStatus().isUnauthorized();

        assertThat(JdbcTestUtils.countRowsInTable(jdbcTemplate, PAYMENT_TABLE)).isZero();
    }

}

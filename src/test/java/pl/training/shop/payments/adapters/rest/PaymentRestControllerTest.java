package pl.training.shop.payments.adapters.rest;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import pl.training.shop.commons.data.MoneyMapperImpl;
import pl.training.shop.commons.data.validation.ValidationExceptionMapperImpl;
import pl.training.shop.commons.web.RestExceptionResponseBuilder;
import pl.training.shop.payments.domain.InvalidPaymentStatusChangeException;
import pl.training.shop.payments.domain.Money;
import pl.training.shop.payments.domain.PaymentNotFoundException;
import pl.training.shop.payments.domain.PaymentRequest;
import pl.training.shop.payments.ports.PaymentService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.springframework.http.HttpHeaders.*;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static pl.training.shop.WebConfiguration.API_VERSION_HEADER;
import static pl.training.shop.payments.PaymentsFixtures.*;
import static pl.training.shop.payments.domain.PaymentStatus.CANCELED;
import static pl.training.shop.payments.domain.PaymentStatus.CONFIRMED;

// Test warstwy web z MockMvcTester - API oparte na AssertJ (alternatywa dla MockMvc + ResultMatchers).
// @WebMvcTest ładuje tylko infrastrukturę MVC dla wskazanego kontrolera (+ @ControllerAdvice, konwertery, filtry, security),
// pozostałe zależności dostarczamy sami:
// - @MockitoBean - mock zastępujący bean w kontekście (tu port/usługa domenowa),
// - @Import - prawdziwe implementacje mapperów (generowane przez MapStruct) i komponentów obsługi błędów.
// @TestPropertySource - nadpisanie właściwości tylko dla tego testu (komunikaty nie zależą od języka systemu).
@WebMvcTest(PaymentRestController.class)
@Import({PaymentRestMapperImpl.class, MoneyMapperImpl.class, RestExceptionResponseBuilder.class, ValidationExceptionMapperImpl.class})
@TestPropertySource(properties = "spring.messages.fallback-to-system-locale=false")
@WithMockUser(roles = "ADMIN")
class PaymentRestControllerTest {

    private static final String PAYMENTS_URI = "/api/payments";

    @Autowired
    private MockMvcTester mvc;
    @MockitoBean
    private PaymentService paymentService;

    // @Nested - grupowanie testów; klasy zagnieżdżone dziedziczą konfigurację kontekstu klasy zewnętrznej
    @Nested
    class GetPaymentById {

        @Test
        void given_existing_payment_when_get_by_id_then_returns_payment() {
            given(paymentService.getById(PAYMENT_ID)).willReturn(PAYMENT);

            var result = mvc.get().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID).accept(APPLICATION_JSON);

            assertThat(result)
                    .hasStatusOk()
                    .hasContentType(APPLICATION_JSON)
                    .bodyJson()
                    .convertTo(PaymentDto.class)
                    .satisfies(paymentDto -> {
                        assertThat(paymentDto.getId()).isEqualTo(PAYMENT_ID);
                        assertThat(paymentDto.getValue()).isEqualTo("1000.00 PLN");
                        assertThat(paymentDto.getStatus()).isEqualTo("STARTED");
                    });
        }

        @Test
        void given_not_existing_payment_when_get_by_id_then_returns_not_found_with_localized_problem_detail() {
            given(paymentService.getById(any())).willThrow(new PaymentNotFoundException());

            var result = mvc.get().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID)
                    .header(ACCEPT_LANGUAGE, "pl-PL");

            assertThat(result)
                    .hasStatus(NOT_FOUND)
                    .hasContentType(APPLICATION_PROBLEM_JSON) // ProblemDetail (RFC 9457)
                    .bodyJson()
                    .extractingPath("$.detail")
                    .isEqualTo("Płatność nie istnieje");
        }

        @Test
        void given_invalid_id_format_when_get_by_id_then_returns_not_found() {
            assertThat(mvc.get().uri(PAYMENTS_URI + "/{id}", "123")).hasStatus(NOT_FOUND);
            then(paymentService).shouldHaveNoInteractions();
        }

    }

    @Nested
    class ProcessPayment {

        @Test
        void given_valid_payment_request_when_process_then_returns_created_payment_with_location() {
            given(paymentService.process(any())).willReturn(PAYMENT);

            var result = mvc.post().uri(PAYMENTS_URI)
                    .contentType(APPLICATION_JSON)
                    .content("""
                            {
                              "id": 1,
                              "value": "1000 PLN"
                            }
                            """)
                    .with(csrf()); // domyślna konfiguracja Spring Security wymaga tokenu CSRF dla POST

            assertThat(result)
                    .hasStatus(CREATED)
                    .hasHeader(LOCATION, "http://localhost/api/payments/" + PAYMENT_ID)
                    .bodyJson()
                    .extractingPath("$.id")
                    .isEqualTo(PAYMENT_ID);

            // ArgumentCaptor - weryfikacja, z jakim argumentem kontroler wywołał usługę
            var captor = ArgumentCaptor.forClass(PaymentRequest.class);
            then(paymentService).should().process(captor.capture());
            assertThat(captor.getValue().getValue()).isEqualTo(new Money(1_000, "PLN"));
        }

        // @ParameterizedTest - ten sam test dla wielu danych wejściowych
        @ParameterizedTest
        @ValueSource(strings = {"", "abc", "100", "100 pln", "-5 PLN"})
        void given_invalid_payment_value_when_process_then_returns_bad_request(String value) {
            var result = mvc.post().uri(PAYMENTS_URI)
                    .contentType(APPLICATION_JSON)
                    .content("""
                            { "id": 1, "value": "%s" }
                            """.formatted(value))
                    .with(csrf());

            assertThat(result)
                    .hasStatus(BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.detail")
                    .asString()
                    .startsWith("Validation error");
            then(paymentService).should(never()).process(any());
        }

    }

    @Nested
    class ConditionalRequestsAndVersioning {

        @Test
        void given_current_etag_when_get_by_id_then_returns_not_modified() {
            given(paymentService.getById(PAYMENT_ID)).willReturn(PAYMENT);
            var eTag = PaymentETag.of(PAYMENT);

            assertThat(mvc.get().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID).header(IF_NONE_MATCH, eTag))
                    .hasStatus(NOT_MODIFIED)
                    .hasHeader(ETAG, eTag);
        }

        @Test
        void given_default_api_version_when_get_by_id_then_returns_deprecation_headers() {
            given(paymentService.getById(PAYMENT_ID)).willReturn(PAYMENT);

            assertThat(mvc.get().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID))
                    .hasStatusOk()
                    .containsHeader("Deprecation")
                    .containsHeader("Sunset");
        }

        @Test
        void given_api_version_2_when_get_by_id_then_returns_amount_and_currency_separately() {
            given(paymentService.getById(PAYMENT_ID)).willReturn(PAYMENT);

            var result = mvc.get().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID).header(API_VERSION_HEADER, "2.0");

            assertThat(result)
                    .hasStatusOk()
                    .doesNotContainHeader("Deprecation")
                    .bodyJson()
                    .convertTo(PaymentDtoV2.class)
                    .satisfies(payment -> {
                        assertThat(payment.amount()).isEqualByComparingTo("1000");
                        assertThat(payment.currency()).isEqualTo("PLN");
                    });
        }

        @Test
        void given_page_size_out_of_range_when_get_started_payments_then_returns_bad_request() {
            assertThat(mvc.get().uri(PAYMENTS_URI + "/started").param("pageSize", "500"))
                    .hasStatus(BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.detail")
                    .asString()
                    .contains("pageSize");
            then(paymentService).shouldHaveNoInteractions();
        }

    }

    @Nested
    class ChangeStatus {

        private static final String STATUS_CHANGE = """
                { "status": "CONFIRMED" }
                """;

        @Test
        void given_current_etag_when_change_status_then_returns_updated_payment() {
            given(paymentService.getById(PAYMENT_ID)).willReturn(PAYMENT);
            given(paymentService.changeStatus(PAYMENT_ID, CONFIRMED)).willReturn(PAYMENT.withStatus(CONFIRMED));

            var result = mvc.patch().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID)
                    .header(IF_MATCH, PaymentETag.of(PAYMENT))
                    .contentType(APPLICATION_JSON)
                    .content(STATUS_CHANGE)
                    .with(csrf());

            assertThat(result)
                    .hasStatusOk()
                    .hasHeader(ETAG, PaymentETag.of(PAYMENT.withStatus(CONFIRMED)))
                    .bodyJson()
                    .extractingPath("$.status")
                    .isEqualTo("CONFIRMED");
        }

        @Test
        void given_stale_etag_when_change_status_then_returns_precondition_failed() {
            given(paymentService.getById(PAYMENT_ID)).willReturn(PAYMENT);

            var result = mvc.patch().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID)
                    .header(IF_MATCH, "\"stale\"")
                    .contentType(APPLICATION_JSON)
                    .content(STATUS_CHANGE)
                    .with(csrf());

            assertThat(result)
                    .hasStatus(PRECONDITION_FAILED)
                    .hasContentType(APPLICATION_PROBLEM_JSON);
            then(paymentService).should(never()).changeStatus(any(), any());
        }

        @Test
        void given_not_allowed_status_change_when_change_status_then_returns_conflict_with_problem_details() {
            given(paymentService.getById(PAYMENT_ID)).willReturn(PAYMENT);
            given(paymentService.changeStatus(PAYMENT_ID, CONFIRMED)).willThrow(new InvalidPaymentStatusChangeException(CANCELED, CONFIRMED));

            var result = mvc.patch().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID)
                    .contentType(APPLICATION_JSON)
                    .content(STATUS_CHANGE)
                    .with(csrf());

            assertThat(result)
                    .hasStatus(HttpStatus.CONFLICT)
                    .hasContentType(APPLICATION_PROBLEM_JSON)
                    .bodyJson()
                    .extractingPath("$.currentStatus")
                    .isEqualTo("CANCELED");
        }

    }

    @Nested
    class DeletePayment {

        @Test
        void given_existing_payment_when_delete_then_returns_no_content() {
            assertThat(mvc.delete().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID).with(csrf()))
                    .hasStatus(NO_CONTENT);
            then(paymentService).should().delete(PAYMENT_ID);
        }

        @Test
        void given_not_existing_payment_when_delete_then_returns_not_found() {
            willThrow(new PaymentNotFoundException()).given(paymentService).delete(PAYMENT_ID);

            assertThat(mvc.delete().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID).with(csrf()))
                    .hasStatus(NOT_FOUND)
                    .hasContentType(APPLICATION_PROBLEM_JSON);
        }

    }

    @Nested
    @WithAnonymousUser // nadpisuje @WithMockUser z klasy zewnętrznej
    class Security {

        @Test
        void given_anonymous_user_when_get_payment_then_returns_unauthorized() {
            assertThat(mvc.get().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID)).hasStatus(UNAUTHORIZED);
            then(paymentService).shouldHaveNoInteractions();
        }

    }

}

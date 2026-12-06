package pl.training.shop.payments.adapters.rest;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import pl.training.shop.commons.data.MoneyMapperImpl;
import pl.training.shop.commons.data.validation.ValidationExceptionMapperImpl;
import pl.training.shop.commons.web.RestExceptionResponseBuilder;
import pl.training.shop.payments.domain.Money;
import pl.training.shop.payments.domain.PaymentNotFoundException;
import pl.training.shop.payments.domain.PaymentRequest;
import pl.training.shop.payments.ports.PaymentService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.http.HttpHeaders.ACCEPT_LANGUAGE;
import static org.springframework.http.HttpHeaders.LOCATION;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static pl.training.shop.payments.PaymentsFixtures.*;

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
        void given_not_existing_payment_when_get_by_id_then_returns_not_found_with_localized_description() {
            given(paymentService.getById(any())).willThrow(new PaymentNotFoundException());

            var result = mvc.get().uri(PAYMENTS_URI + "/{id}", PAYMENT_ID)
                    .header(ACCEPT_LANGUAGE, "pl-PL");

            assertThat(result)
                    .hasStatus(NOT_FOUND)
                    .bodyJson()
                    .extractingPath("$.description")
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
                    .extractingPath("$.description")
                    .asString()
                    .startsWith("Validation error");
            then(paymentService).should(never()).process(any());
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

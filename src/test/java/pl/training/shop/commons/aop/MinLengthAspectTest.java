package pl.training.shop.commons.aop;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import pl.training.shop.payments.domain.PaymentProcessor;
import pl.training.shop.payments.ports.PaymentRepository;
import pl.training.shop.payments.ports.PaymentService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.context.TestConstructor.AutowireMode.ALL;
import static pl.training.shop.payments.PaymentsFixtures.*;

// @SpringJUnitConfig - test na "czystym" kontekście Spring (bez Spring Boot i autokonfiguracji),
// zbudowanym wyłącznie z jawnie wskazanej konfiguracji (tu: zagnieżdżona klasa Config wykrywana automatycznie).
// Sprawdzamy, czy aspekt MinLengthAspect waliduje argumenty metod beana PaymentProcessor.
// @TestConstructor(autowireMode = ALL) - zależności wstrzykiwane przez konstruktor klasy testowej (pola final).
@SpringJUnitConfig
@TestConstructor(autowireMode = ALL)
class MinLengthAspectTest {

    @Configuration
    @EnableAspectJAutoProxy
    @Import(MinLengthAspect.class)
    static class Config {

        @Bean
        public PaymentProcessor paymentProcessor(PaymentRepository paymentRepository) {
            return new PaymentProcessor(() -> PAYMENT_ID, value -> value, paymentRepository, () -> TIMESTAMP);
        }

    }

    // @MockitoBean działa również bez Spring Boot - to mechanizm Spring TestContext Framework
    @MockitoBean
    private PaymentRepository paymentRepository;
    private final PaymentService paymentService;

    MinLengthAspectTest(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Test
    void given_too_short_id_when_get_by_id_then_throws_exception() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> paymentService.getById("123"))
                .withMessageContaining("minimum length is: 16");
        then(paymentRepository).shouldHaveNoInteractions();
    }

    @Test
    void given_valid_id_when_get_by_id_then_returns_payment() {
        given(paymentRepository.findById(PAYMENT_ID)).willReturn(Optional.of(PAYMENT));
        assertThat(paymentService.getById(PAYMENT_ID)).isEqualTo(PAYMENT);
    }

}

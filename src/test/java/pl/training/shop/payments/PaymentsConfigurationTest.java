package pl.training.shop.payments;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import pl.training.shop.payments.domain.Money;
import pl.training.shop.payments.domain.PaymentFeeCalculator;
import pl.training.shop.payments.domain.PaymentIdGenerator;
import pl.training.shop.payments.ports.PaymentRepository;
import pl.training.shop.payments.ports.PaymentService;
import pl.training.shop.payments.ports.TimeProvider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static pl.training.shop.payments.PaymentsFixtures.TIMESTAMP;

// ApplicationContextRunner - lekki sposób testowania konfiguracji Springa (bez @SpringBootTest):
// każde wywołanie run(...) tworzy i zamyka osobny, minimalny kontekst z wybraną konfiguracją i beanami,
// a AssertJ (ApplicationContextAssert) pozwala sprawdzić jego zawartość lub błąd startu.
class PaymentsConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(PaymentsConfiguration.class)
            .withBean(TimeProvider.class, () -> () -> TIMESTAMP);

    @Test
    void given_required_dependencies_when_context_starts_then_payment_beans_are_created() {
        contextRunner
                .withBean("jpaPaymentRepositoryAdapter", PaymentRepository.class, () -> mock(PaymentRepository.class))
                .run(context -> {
                    assertThat(context)
                            .hasNotFailed()
                            .hasSingleBean(PaymentService.class)
                            .hasSingleBean(PaymentIdGenerator.class)
                            .hasBean("percentagePaymentFeeCalculator");
                    var feeCalculator = context.getBean(PaymentFeeCalculator.class);
                    assertThat(feeCalculator.calculateFee(new Money(100, "PLN"))).isEqualTo(new Money(1, "PLN"));
                });
    }

    @Test
    void given_repository_with_unexpected_name_when_context_starts_then_startup_fails() {
        contextRunner
                .withBean("mongoPaymentRepositoryAdapter", PaymentRepository.class, () -> mock(PaymentRepository.class))
                .run(context -> assertThat(context)
                        .hasFailed()
                        .getFailure()
                        .rootCause()
                        .hasMessageContaining("jpaPaymentRepositoryAdapter")); // wymagany przez @Qualifier
    }

}

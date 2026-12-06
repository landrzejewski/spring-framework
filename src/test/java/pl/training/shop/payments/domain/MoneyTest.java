package pl.training.shop.payments.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.params.provider.Arguments.arguments;

// Zwykły test jednostkowy (bez Springa) - testy parametryzowane JUnit i asercje AssertJ
class MoneyTest {

    private static final Currency PLN = Currency.getInstance("PLN");

    // @CsvSource - dane testowe w formacie CSV, konwertowane automatycznie na typy parametrów
    @ParameterizedTest(name = "\"{0}\" -> {1} {2}")
    @CsvSource({
            "100 PLN,     100.00, PLN",
            "0.5 EUR,     0.50,   EUR",
            "10.999 USD,  11.00,  USD",
            "'  7 JPY  ', 7,      JPY"
    })
    void given_valid_text_when_parse_then_returns_money_rounded_to_currency_fraction_digits(String text, BigDecimal amount, String currencyCode) {
        var money = Money.parse(text);
        assertThat(money.amount()).isEqualTo(amount);
        assertThat(money.currency().getCurrencyCode()).isEqualTo(currencyCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "PLN", "100", "abc PLN", "100 XYZ", "100 PLN EUR"})
    void given_invalid_text_when_parse_then_throws_exception(String text) {
        assertThatIllegalArgumentException().isThrownBy(() -> Money.parse(text));
    }

    // @MethodSource - argumenty dostarczane przez metodę (dowolne obiekty)
    @ParameterizedTest
    @MethodSource("additions")
    void given_money_values_when_add_then_returns_sum(Money money, Money otherMoney, Money expectedSum) {
        assertThat(money.add(otherMoney)).isEqualTo(expectedSum);
    }

    static Stream<Arguments> additions() {
        return Stream.of(
                arguments(new Money(10, PLN), new Money(5.5, PLN), new Money(15.5, PLN)),
                arguments(new Money(0, PLN), new Money(0.01, PLN), new Money(0.01, PLN))
        );
    }

    @Test
    void given_amounts_with_different_scale_when_compare_then_are_equal() {
        assertThat(new Money(new BigDecimal("10"), PLN)).isEqualTo(new Money(new BigDecimal("10.000"), PLN));
    }

    @Test
    void given_money_when_format_and_parse_then_returns_equal_money() {
        var money = new Money(1_000, PLN);
        assertThat(Money.parse(money.toString())).isEqualTo(money);
    }

    @Test
    void given_negative_amount_when_create_then_throws_exception() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Money(-1, PLN))
                .withMessageContaining("greater than or equal zero");
    }

    @Test
    void given_different_currencies_when_add_then_throws_exception() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Money(10, PLN).add(new Money(10, "EUR")))
                .withMessage("Currency does not match");
    }

}

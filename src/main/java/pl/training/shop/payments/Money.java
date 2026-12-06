package pl.training.shop.payments;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.util.Currency;

import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_EVEN;

@Embeddable
public record Money(BigDecimal amount, Currency currency) {

    public Money {
        if (amount.compareTo(ZERO) < 0) {
            throw new IllegalArgumentException("Amount must be greater than or equal zero");
        }
        amount = amount.setScale(Math.max(currency.getDefaultFractionDigits(), 0), HALF_EVEN);
    }

    public Money(final double amount, final Currency currency) {
        this(BigDecimal.valueOf(amount), currency);
    }

    public Money(final double amount, final String currencyCode) {
        this(amount, Currency.getInstance(currencyCode));
    }

    public static Money parse(final String text) {
        var parts = text.trim().split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid money format: " + text);
        }
        return new Money(new BigDecimal(parts[0]), Currency.getInstance(parts[1]));
    }

    public Money add(final Money money) {
        checkCurrency(money);
        return new Money(amount.add(money.amount), currency);
    }

    public Money subtract(final Money money) {
        checkCurrency(money);
        return new Money(amount.subtract(money.amount), currency);
    }

    public Money multiply(final double multiplier) {
        return new Money(amount.multiply(BigDecimal.valueOf(multiplier)), currency);
    }

    public boolean isGreaterOrEqual(final Money money) {
        checkCurrency(money);
        return amount.compareTo(money.amount) >= 0;
    }

    private void checkCurrency(final Money money) {
        if (!currency.equals(money.currency)) {
            throw new IllegalArgumentException("Currency does not match");
        }
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency.getCurrencyCode();
    }

}

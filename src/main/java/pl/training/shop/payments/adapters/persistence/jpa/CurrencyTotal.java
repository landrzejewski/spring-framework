package pl.training.shop.payments.adapters.persistence.jpa;

// Wynik zapytania agregującego (JPQL: select new ... group by ...)
public record CurrencyTotal(String currencyCode, double total, long count) {
}

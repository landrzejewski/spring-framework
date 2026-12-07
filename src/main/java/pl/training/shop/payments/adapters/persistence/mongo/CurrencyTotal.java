package pl.training.shop.payments.adapters.persistence.mongo;

// Wynik agregacji (suma i liczba płatności w danej walucie)
public record CurrencyTotal(String currencyCode, double total, long count) {
}

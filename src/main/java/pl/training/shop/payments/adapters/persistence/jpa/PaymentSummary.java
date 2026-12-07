package pl.training.shop.payments.adapters.persistence.jpa;

// Projekcja DTO (klasa/rekord) - nazwy parametrów konstruktora odpowiadają właściwościom encji,
// Spring Data generuje zapytanie z wyrażeniem konstruktora (select new ...)
public record PaymentSummary(String id, double value, String currencyCode, String status) {
}

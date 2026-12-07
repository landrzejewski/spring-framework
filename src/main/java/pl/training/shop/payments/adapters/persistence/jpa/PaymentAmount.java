package pl.training.shop.payments.adapters.persistence.jpa;

// Projekcja interfejsowa "zamknięta" (closed) - wszystkie gettery odpowiadają właściwościom encji,
// więc Spring Data pobiera z bazy tylko te kolumny. Metody default mogą wyliczać wartości pochodne.
public interface PaymentAmount {

    String getId();

    double getValue();

    String getCurrencyCode();

    default String getFormatted() {
        return "%.2f %s".formatted(getValue(), getCurrencyCode());
    }

}

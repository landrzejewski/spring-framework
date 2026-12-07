package pl.training.shop.payments.domain;

public enum PaymentStatus {

    STARTED, CONFIRMED, FAILED, CANCELED;

    // Dozwolone przejścia: STARTED -> CONFIRMED | FAILED | CANCELED, pozostałe statusy są końcowe
    public boolean canChangeTo(PaymentStatus status) {
        return this == STARTED && status != STARTED;
    }

}

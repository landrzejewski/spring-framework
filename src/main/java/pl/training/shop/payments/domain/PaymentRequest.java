package pl.training.shop.payments.domain;

import java.util.Objects;

public final class PaymentRequest {

    private final Long id;
    private final Money value;

    public PaymentRequest(Long id, Money value) {
        this.id = id;
        this.value = value;
    }

    public Long getId() {
        return id;
    }

    public Money getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PaymentRequest that)) {
            return false;
        }
        return Objects.equals(id, that.id)
                && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, value);
    }

    @Override
    public String toString() {
        return "PaymentRequest(id=" + id + ", value=" + value + ")";
    }

}

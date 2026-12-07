package pl.training.shop.payments.domain;

import java.time.Instant;
import java.util.Objects;

public final class Payment {

    private final String id;
    private final Money value;
    private final Instant timestamp;
    private final PaymentStatus status;

    Payment(String id, Money value, Instant timestamp, PaymentStatus status) {
        this.id = id;
        this.value = value;
        this.timestamp = timestamp;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public Money getValue() {
        return value;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Payment that)) {
            return false;
        }
        return Objects.equals(id, that.id)
                && Objects.equals(value, that.value)
                && Objects.equals(timestamp, that.timestamp)
                && Objects.equals(status, that.status);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, value, timestamp, status);
    }

    @Override
    public String toString() {
        return "Payment(id=" + id
                + ", value=" + value
                + ", timestamp=" + timestamp
                + ", status=" + status
                + ")";
    }

    public Payment withStatus(PaymentStatus status) {
        return new Payment(id, value, timestamp, status);
    }

    public static PaymentBuilder builder() {
        return new PaymentBuilder();
    }

    public static class PaymentBuilder {

        private String id;
        private Money value;
        private Instant timestamp;
        private PaymentStatus status;

        public PaymentBuilder id(String id) {
            this.id = id;
            return this;
        }

        public PaymentBuilder value(Money value) {
            this.value = value;
            return this;
        }

        public PaymentBuilder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public PaymentBuilder status(PaymentStatus status) {
            this.status = status;
            return this;
        }

        public Payment build() {
            return new Payment(id, value, timestamp, status);
        }

    }

}

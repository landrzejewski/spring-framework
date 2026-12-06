package pl.training.shop.payments;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.time.Instant;
import java.util.Objects;

@Entity
public class Payment {

    @Id
    private String id;
    @Embedded
    private Money value;
    private Instant timestamp;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    public Payment() {
    }

    public Payment(String id, Money value, Instant timestamp, PaymentStatus status) {
        this.id = id;
        this.value = value;
        this.timestamp = timestamp;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Money getValue() {
        return value;
    }

    public void setValue(Money value) {
        this.value = value;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Payment that)) {
            return false;
        }
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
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

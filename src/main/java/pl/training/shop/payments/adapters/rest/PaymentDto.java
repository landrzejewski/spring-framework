package pl.training.shop.payments.adapters.rest;

import java.time.Instant;
import java.util.Objects;

public class PaymentDto {

    private String id;
    private String value;
    private Instant timestamp;
    private String status;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PaymentDto that)) {
            return false;
        }
        return Objects.equals(getId(), that.getId())
                && Objects.equals(getValue(), that.getValue())
                && Objects.equals(getTimestamp(), that.getTimestamp())
                && Objects.equals(getStatus(), that.getStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getValue(), getTimestamp(), getStatus());
    }

    @Override
    public String toString() {
        return "PaymentDto(id=" + getId()
                + ", value=" + getValue()
                + ", timestamp=" + getTimestamp()
                + ", status=" + getStatus()
                + ")";
    }

}

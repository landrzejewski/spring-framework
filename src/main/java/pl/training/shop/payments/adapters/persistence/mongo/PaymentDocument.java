package pl.training.shop.payments.adapters.persistence.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import pl.training.shop.payments.adapters.persistence.jpa.PaymentPropertyEntity;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Document(collection = "payments")
public class PaymentDocument {

    @Id
    private String id;
    private double value;
    private String currencyCode;
    private Instant timestamp;
    private String status;
    private List<PaymentPropertyEntity> properties;

    @Override
    public String toString() {
        return "PaymentEntity{" +
                "id='" + id + '\'' +
                ", value=" + value +
                ", currencyCode='" + currencyCode + '\'' +
                '}';
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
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

    public List<PaymentPropertyEntity> getProperties() {
        return properties;
    }

    public void setProperties(List<PaymentPropertyEntity> properties) {
        this.properties = properties;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PaymentDocument that)) {
            return false;
        }
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

}

package pl.training.shop.payments.adapters.persistence.jpa;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@NamedEntityGraph(name = PaymentEntity.WITH_PROPERTIES, attributeNodes = @NamedAttributeNode("properties"))
@NamedQuery(name = PaymentEntity.FIND_WITH_CURRENCY_CODE, query = "select p from Payment p where p.currencyCode = :code")
@Entity(name = "Payment")
public class PaymentEntity {

    public static final String FIND_WITH_CURRENCY_CODE = "PaymentEntity.FIND_WITH_CURRENCY_CODE";
    public static final String WITH_PROPERTIES = "PaymentEntity.WITH_PROPERTIES";

    @Id
    private String id;
    @Column(name = "amount")
    private double value;
    private String currencyCode;
    private Instant timestamp;
    private String status;
    @JoinColumn
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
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
        if (!(other instanceof PaymentEntity that)) {
            return false;
        }
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

}

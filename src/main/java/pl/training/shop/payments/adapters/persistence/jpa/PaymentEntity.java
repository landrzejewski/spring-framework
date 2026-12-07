package pl.training.shop.payments.adapters.persistence.jpa;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.AbstractAggregateRoot;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@NamedEntityGraph(name = PaymentEntity.WITH_PROPERTIES, attributeNodes = @NamedAttributeNode("properties"))
@NamedQuery(name = PaymentEntity.FIND_WITH_CURRENCY_CODE, query = "select p from Payment p where p.currencyCode = :code")
@EntityListeners(AuditingEntityListener.class) // audyt - uzupełnianie pól @CreatedDate, @CreatedBy, @LastModifiedDate
@Entity(name = "Payment")
// AbstractAggregateRoot - pozwala rejestrować zdarzenia domenowe publikowane przez Spring Data przy save()
public class PaymentEntity extends AbstractAggregateRoot<PaymentEntity> {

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
    // Blokowanie optymistyczne - wersja zwiększana przy każdej aktualizacji,
    // zapis nieaktualnej wersji kończy się wyjątkiem OptimisticLockingFailureException
    @Version
    private Long version;
    // Pola audytowe - wartości ustawiane automatycznie (wymaga @EnableJpaAuditing, zob. JpaConfiguration)
    @CreatedDate
    private Instant createdAt;
    @CreatedBy
    private String createdBy;
    @LastModifiedDate
    private Instant updatedAt;

    // Zmiana stanu z rejestracją zdarzenia domenowego - zostanie opublikowane przy wywołaniu repository.save(...)
    public void complete() {
        status = "COMPLETED";
        registerEvent(new PaymentCompletedEvent(id));
    }

    @Override
    public String toString() {
        return "PaymentEntity{" +
                "id='" + id + '\'' +
                ", value=" + value +
                ", currencyCode='" + currencyCode + '\'' +
                ", status='" + status + '\'' +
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

    public Long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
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

package pl.training.shop.payments.adapters.persistence.jpa;

import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.List;

// Specyfikacje (Criteria API) jako metody fabrykujące - małe, nazwane warunki, które można dowolnie łączyć:
// spec1.and(spec2).or(spec3), Specification.not(spec), Specification.allOf(...), Specification.anyOf(...)
public final class PaymentSpecifications {

    private PaymentSpecifications() {
    }

    // Specification - dostęp do Root, CriteriaQuery i CriteriaBuilder (np. sortowanie, distinct, złączenia, podzapytania)
    public static Specification<PaymentEntity> hasStatus(String status) {
        return (root, query, builder) -> builder.equal(root.get("status"), status);
    }

    public static Specification<PaymentEntity> valueGreaterThanOrEqual(double value) {
        return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("value"), value);
    }

    public static Specification<PaymentEntity> hasProperties() {
        return (root, query, builder) -> {
            query.distinct(true);
            return builder.isNotEmpty(root.<List<PaymentPropertyEntity>>get("properties"));
        };
    }

    // PredicateSpecification (Spring Data JPA 4) - uproszczona forma: tylko From i CriteriaBuilder,
    // można jej używać w zapytaniach (findAll, count, exists), a także w operacjach masowych update/delete
    public static PredicateSpecification<PaymentEntity> hasCurrency(String currencyCode) {
        return (from, builder) -> builder.equal(from.get("currencyCode"), currencyCode);
    }

    public static PredicateSpecification<PaymentEntity> withStatus(String status) {
        return (from, builder) -> builder.equal(from.get("status"), status);
    }

    public static PredicateSpecification<PaymentEntity> createdBefore(Instant timestamp) {
        return (from, builder) -> builder.lessThan(from.get("timestamp"), timestamp);
    }

}

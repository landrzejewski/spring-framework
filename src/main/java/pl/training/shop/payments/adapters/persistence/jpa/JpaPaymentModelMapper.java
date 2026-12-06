package pl.training.shop.payments.adapters.persistence.jpa;

import org.springframework.stereotype.Component;
import pl.training.shop.payments.domain.Money;
import pl.training.shop.payments.domain.Payment;
import pl.training.shop.payments.domain.PaymentStatus;

@Component
public class JpaPaymentModelMapper {

    public PaymentEntity toEntity(Payment payment) {
        var paymentEntity = new PaymentEntity();
        paymentEntity.setId(payment.getId());
        paymentEntity.setValue(payment.getValue().amount().doubleValue());
        paymentEntity.setCurrencyCode(payment.getValue().currency().getCurrencyCode());
        paymentEntity.setStatus(payment.getStatus().name());
        paymentEntity.setTimestamp(payment.getTimestamp());
        return paymentEntity;
    }

    public Payment toDomain(PaymentEntity paymentEntity) {
        return Payment.builder()
                .id(paymentEntity.getId())
                .value(new Money(paymentEntity.getValue(), paymentEntity.getCurrencyCode()))
                .status(PaymentStatus.valueOf(paymentEntity.getStatus()))
                .timestamp(paymentEntity.getTimestamp())
                .build();
    }

}

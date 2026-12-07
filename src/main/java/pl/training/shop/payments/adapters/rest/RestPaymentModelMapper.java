package pl.training.shop.payments.adapters.rest;

import org.springframework.stereotype.Component;
import pl.training.shop.payments.domain.Money;
import pl.training.shop.payments.domain.Payment;
import pl.training.shop.payments.domain.PaymentRequest;

@Component
public class RestPaymentModelMapper {

    public PaymentRequest toDomain(PaymentRequestDto paymentRequestDto) {
        var amount = Money.parse(paymentRequestDto.getValue());
        return new PaymentRequest(paymentRequestDto.getId(), amount);
    }

    public PaymentDto toDto(Payment payment) {
        var paymentDto = new PaymentDto();
        paymentDto.setId(payment.getId());
        paymentDto.setStatus(payment.getStatus().name());
        paymentDto.setValue(payment.getValue().toString());
        paymentDto.setTimestamp(payment.getTimestamp());
        return paymentDto;
    }

    public PaymentDtoV2 toDtoV2(Payment payment) {
        var value = payment.getValue();
        return new PaymentDtoV2(payment.getId(), value.amount(), value.currency().getCurrencyCode(), payment.getStatus().name(), payment.getTimestamp());
    }

}

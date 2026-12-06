package pl.training.shop.payments.domain;

public interface PaymentFeeCalculator {

    Money calculateFee(Money paymentValue);

}

package pl.training.shop.payments;

public interface PaymentFeeCalculator {

    Money calculateFee(Money paymentValue);

}

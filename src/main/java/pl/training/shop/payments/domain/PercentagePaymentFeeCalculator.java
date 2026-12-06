package pl.training.shop.payments.domain;

public class PercentagePaymentFeeCalculator implements PaymentFeeCalculator {

    private final double percentage;

    public PercentagePaymentFeeCalculator(double percentage) {
        this.percentage = percentage;
    }

    @Override
    public Money calculateFee(Money paymentValue) {
        return paymentValue.multiply(percentage);
    }

}

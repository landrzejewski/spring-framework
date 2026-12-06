package pl.training.shop.payments;

public class PaymentFeeCalculator {

    private final double percentage;

    public PaymentFeeCalculator(double percentage) {
        this.percentage = percentage;
    }

    public Money calculateFee(Money paymentValue) {
        return paymentValue.multiply(percentage);
    }

}

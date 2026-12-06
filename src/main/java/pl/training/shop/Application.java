package pl.training.shop;

import pl.training.shop.payments.Money;
import pl.training.shop.payments.PaymentProcessor;
import pl.training.shop.payments.PaymentRequest;

import java.util.logging.Logger;

public class Application {

    private static final Logger log = Logger.getLogger(Application.class.getName());

    private static final String DEFAULT_CURRENCY_CODE = "PLN";

    public static void main(String[] args) {
        var paymentService = new PaymentProcessor();
        var paymentRequest = new PaymentRequest(1L, new Money(1_000, DEFAULT_CURRENCY_CODE));
        var payment = paymentService.process(paymentRequest);
        log.info(payment.toString());
    }

}

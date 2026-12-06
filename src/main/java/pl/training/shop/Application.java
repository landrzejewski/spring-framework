package pl.training.shop;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import pl.training.shop.payments.domain.Money;
import pl.training.shop.payments.domain.PaymentRequest;
import pl.training.shop.payments.domain.PaymentService;

import java.util.logging.Logger;

public class Application {

    private static final Logger log = Logger.getLogger(Application.class.getName());

    private static final String DEFAULT_CURRENCY_CODE = "PLN";

    public static void main(String[] args) {
        try (var container = new AnnotationConfigApplicationContext(ApplicationConfiguration.class)) {
            var paymentService = container.getBean(PaymentService.class);
            var paymentRequest = new PaymentRequest(1L, new Money(1_000, DEFAULT_CURRENCY_CODE));
            var payment = paymentService.process(paymentRequest);
            log.info(payment.toString());
            // log.info(paymentService.getById("1").toString());
        }
    }

}

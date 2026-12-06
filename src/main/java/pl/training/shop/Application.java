package pl.training.shop;

import org.springframework.context.support.ClassPathXmlApplicationContext;
import pl.training.shop.payments.Money;
import pl.training.shop.payments.PaymentRequest;
import pl.training.shop.payments.PaymentService;

import java.util.logging.Logger;

public class Application {

    private static final Logger log = Logger.getLogger(Application.class.getName());

    private static final String APPLICATION_CONFIGURATION = "application.xml";
    private static final String DEFAULT_CURRENCY_CODE = "PLN";

    public static void main(String[] args) {
        try (var container = new ClassPathXmlApplicationContext(APPLICATION_CONFIGURATION)) {
            var paymentService = container.getBean(PaymentService.class);
            var paymentRequest = new PaymentRequest(1L, new Money(1_000, DEFAULT_CURRENCY_CODE));
            var payment = paymentService.process(paymentRequest);
            log.info(payment.toString());
        }
    }

}

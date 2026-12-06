package pl.training.shop.payments;

import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class ConsolePaymentLoggerAspect {

    private static final Logger log = Logger.getLogger(ConsolePaymentLoggerAspect.class.getName());

    private static final String LOG_FORMAT = "A new payment of %s has been initiated";

    @AfterReturning(value = "bean(paymentProcessor)", returning = "payment")
    public void log(Payment payment) {
        log.info(LOG_FORMAT.formatted(payment.getValue()));
    }

}

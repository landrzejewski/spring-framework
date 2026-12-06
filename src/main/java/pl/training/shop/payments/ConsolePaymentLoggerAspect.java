package pl.training.shop.payments;

import java.util.logging.Logger;

public class ConsolePaymentLoggerAspect {

    private static final Logger log = Logger.getLogger(ConsolePaymentLoggerAspect.class.getName());

    private static final String LOG_FORMAT = "A new payment of %s has been initiated";

    public void log(Payment payment) {
        log.info(LOG_FORMAT.formatted(payment.getValue()));
    }

}

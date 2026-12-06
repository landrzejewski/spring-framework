package pl.training.shop.payments;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

import java.util.logging.Logger;

public class PaymentCreatedEventListener {

    private static final Logger log = Logger.getLogger(PaymentCreatedEventListener.class.getName());

    @Async
    @EventListener
    public void onPaymentCreated(Payment payment) {
        log.info("New payment event (created) " + payment);
    }

}

package pl.training.shop.payments.adapters.persistence.jpa;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.logging.Logger;

import static org.springframework.transaction.event.TransactionPhase.AFTER_COMMIT;

@Component
public class PaymentEventsListener {

    private static final Logger log = Logger.getLogger(PaymentEventsListener.class.getName());

    // Zdarzenie obsługiwane dopiero po zatwierdzeniu transakcji (przy rollbacku nie zostanie obsłużone),
    // zwykły @EventListener obsłużyłby je od razu, w trakcie wywołania save()
    @TransactionalEventListener(phase = AFTER_COMMIT)
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        log.info("Payment completed (domain event after commit): " + event.paymentId());
    }

}

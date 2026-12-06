package pl.training.shop.payments;

import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.ApplicationEventPublisher;

@Aspect
public class PaymentCreatedPublisher /* implements ApplicationEventPublisherAware */ {

    private final ApplicationEventPublisher publisher;

    public PaymentCreatedPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @AfterReturning(value = "@annotation(pl.training.shop.commons.aop.Loggable)", returning = "payment")
    public void onPaymentCreated(Payment payment) {
        publisher.publishEvent(payment);
    }

    /*@Override
    public void setApplicationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }*/

}

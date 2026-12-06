package pl.training.shop.payments;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;

import java.util.logging.Logger;

@Order(10_000)
// Dzialnie aspektu wymaga stworzenia komponentu Spring i oznaczenia adnotacją @Aspect
@Aspect
public class ConsolePaymentLoggerAspect {

    private static final Logger log = Logger.getLogger(ConsolePaymentLoggerAspect.class.getName());

    @Pointcut("execution(* pl.training.shop.pay*.*Processor.proc*(..))")
    // @Pointcut("execution(pl.training.shop.payments.Payment pl.training.shop.payments.PaymentProcessor.process(pl.training.shop.payments.PaymentRequest))")
    // @Pointcut("@annotation(pl.training.shop.commons.aop.Loggable)")
    // @Pointcut("bean(paymentProcessor)")
    void process() {
    }

    @Before("process() && args(paymentRequest)")
    public void beforeProcess(JoinPoint joinPoint, PaymentRequest paymentRequest) {
        // var paymentRequest = (PaymentRequest) joinPoint.getArgs()[0];
        log.info("New payment request: " + paymentRequest);
    }

    @AfterReturning(value = "process()", returning = "payment")
    public void onSuccess(Payment payment) {
        log.info("A new payment of %s has been initiated".formatted(payment));
    }

    @AfterThrowing(value = "process()", throwing = "exception")
    public void onFailure(JoinPoint joinPoint, RuntimeException exception) {
        log.info("Payment processing failed with exception: %s (method: %s)"
                .formatted(exception.getClass().getSimpleName(), joinPoint.getSignature()));
    }

    @After("process()")
    public void afterProcess() {
        log.info("Payment processing complete");
    }

}

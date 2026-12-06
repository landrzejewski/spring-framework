package pl.training.shop.payments;

import java.util.logging.Logger;

public class ConsoleLoggerPaymentServiceProxy implements PaymentService {

    private static final Logger log = Logger.getLogger(ConsoleLoggerPaymentServiceProxy.class.getName());

    private static final String LOG_FORMAT = "A new payment of %s has been initiated";

    private final PaymentService paymentService;

    public ConsoleLoggerPaymentServiceProxy(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Override
    public Payment process(PaymentRequest paymentRequest) {
        var payment = paymentService.process(paymentRequest);
        log.info(LOG_FORMAT.formatted(payment.getValue()));
        return payment;
    }

}

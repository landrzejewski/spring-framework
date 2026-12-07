package pl.training.shop.payments.domain;

import pl.training.shop.commons.aop.Atomic;
import pl.training.shop.commons.aop.Loggable;
import pl.training.shop.time.TimeProvider;

import java.util.logging.Logger;

@Atomic
public class PaymentProcessor {

    private static final Logger log = Logger.getLogger(PaymentProcessor.class.getName());

    private final PaymentIdGenerator paymentIdGenerator;
    private final PaymentFeeCalculator paymentFeeCalculator;
    private final PaymentRepository paymentsRepository;
    private TimeProvider timeProvider;

    public PaymentProcessor(PaymentIdGenerator paymentIdGenerator, PaymentFeeCalculator paymentFeeCalculator, PaymentRepository paymentsRepository) {
        this.paymentIdGenerator = paymentIdGenerator;
        this.paymentFeeCalculator = paymentFeeCalculator;
        this.paymentsRepository = paymentsRepository;
    }

    // @Lock(type = WRITE)
    // @Retry
    // @Timer(timeUnit = MS)
    @Loggable
    public Payment process(PaymentRequest paymentRequest) {
        var paymentValue = calculatePaymentValue(paymentRequest.getValue());
        var payment = createPayment(paymentValue);
        return paymentsRepository.save(payment);
    }

    public Payment changeStatus(String id, PaymentStatus status) {
        var payment = getPayment(id);
        if (!payment.getStatus().canChangeTo(status)) {
            throw new InvalidPaymentStatusChangeException(payment.getStatus(), status);
        }
        return paymentsRepository.save(payment.withStatus(status));
    }

    public void delete(String id) {
        var payment = getPayment(id);
        paymentsRepository.deleteById(payment.getId());
    }

    private Payment getPayment(String id) {
        return paymentsRepository.findById(id)
                .orElseThrow(PaymentNotFoundException::new);
    }

    private Payment createPayment(Money paymentValue) {
        return Payment.builder()
                .id(paymentIdGenerator.getNext())
                .value(paymentValue)
                .timestamp(timeProvider.getTimestamp())
                .status(PaymentStatus.STARTED)
                .build();
    }

    private Money calculatePaymentValue(Money paymentValue) {
        var paymentFee = paymentFeeCalculator.calculateFee(paymentValue);
        return paymentValue.add(paymentFee);
    }

    public void setTimeProvider(TimeProvider timeProvider) {
        this.timeProvider = timeProvider;
    }

}

package pl.training.shop.payments.domain;

import pl.training.shop.commons.aop.Atomic;
import pl.training.shop.commons.aop.Loggable;
import pl.training.shop.commons.aop.MinLength;
import pl.training.shop.commons.data.Page;
import pl.training.shop.commons.data.ResultPage;
import pl.training.shop.payments.ports.PaymentRepository;
import pl.training.shop.payments.ports.PaymentService;
import pl.training.shop.payments.ports.TimeProvider;

import java.util.logging.Logger;

@Atomic
public class PaymentProcessor implements PaymentService {

    private static final Logger log = Logger.getLogger(PaymentProcessor.class.getName());

    private final PaymentIdGenerator paymentIdGenerator;
    private final PaymentFeeCalculator paymentFeeCalculator;
    private final PaymentRepository paymentsRepository;
    private final TimeProvider timeProvider;

    public PaymentProcessor(PaymentIdGenerator paymentIdGenerator, PaymentFeeCalculator paymentFeeCalculator, PaymentRepository paymentsRepository, TimeProvider timeProvider) {
        this.paymentIdGenerator = paymentIdGenerator;
        this.paymentFeeCalculator = paymentFeeCalculator;
        this.paymentsRepository = paymentsRepository;
        this.timeProvider = timeProvider;
    }

    @Loggable
    @Override
    public Payment process(PaymentRequest paymentRequest) {
        var paymentValue = calculatePaymentValue(paymentRequest.getValue());
        var payment = createPayment(paymentValue);
        return paymentsRepository.save(payment);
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

    @Override
    public Payment getById(@MinLength(16) String id) {
        return paymentsRepository.findById(id)
                .orElseThrow(PaymentNotFoundException::new);
    }

    @Override
    public ResultPage<Payment> getByStatus(PaymentStatus paymentStatus, Page page) {
        return paymentsRepository.findByStatus(paymentStatus, page);
    }

    @Override
    public Payment changeStatus(String id, PaymentStatus status) {
        var payment = getById(id);
        if (!payment.getStatus().canChangeTo(status)) {
            throw new InvalidPaymentStatusChangeException(payment.getStatus(), status);
        }
        return paymentsRepository.save(payment.withStatus(status));
    }

    @Override
    public void delete(String id) {
        var payment = getById(id);
        paymentsRepository.deleteById(payment.getId());
    }

    public void init() {
        log.info("Initializing Payment processor");
    }

    public void destroy() {
        log.info("Destroying Payment processor");
    }

}

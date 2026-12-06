package pl.training.shop.payments.domain;

import pl.training.shop.commons.aop.Atomic;
import pl.training.shop.commons.aop.MinLength;
import pl.training.shop.commons.data.PageDefinition;
import pl.training.shop.commons.data.ResultPage;

import java.util.logging.Logger;

@Atomic
public class PaymentSearch {

    private static final Logger log = Logger.getLogger(PaymentSearch.class.getName());

    private final PaymentRepository paymentsRepository;

    public PaymentSearch(PaymentRepository paymentsRepository) {
        this.paymentsRepository = paymentsRepository;
    }

    public Payment getById(@MinLength(16) String id) {
        return paymentsRepository.findById(id)
                .orElseThrow(PaymentNotFoundException::new);
    }

    public ResultPage<Payment> getByStatus(PaymentStatus status, PageDefinition pageDefinition) {
        return paymentsRepository.findByStatus(status, pageDefinition);
    }

}

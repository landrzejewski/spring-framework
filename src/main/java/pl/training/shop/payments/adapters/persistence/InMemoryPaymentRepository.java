package pl.training.shop.payments.adapters.persistence;

import org.springframework.stereotype.Repository;
import pl.training.shop.payments.domain.Payment;
import pl.training.shop.payments.domain.PaymentRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryPaymentRepository implements PaymentRepository {

    private Map<String, Payment> payments = new HashMap<>();


    @Override
    public Optional<Payment> findById(String id) {
        return Optional.ofNullable(payments.get(id));
    }

    @Override
    public Payment save(Payment payment) {
        payments.put(payment.getId(), payment);
        return payment;
    }

    public void setPayments(Map<String, Payment> payments) {
        this.payments = payments;
    }

}

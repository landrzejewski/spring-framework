package pl.training.shop.payments;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class InMemoryPaymentRepository implements PaymentRepository {

    private Map<String, Payment> payments = new HashMap<>();

    @Override
    public Payment save(Payment payment) {
        payments.put(payment.getId(), payment);
        return payment;
    }

    public void setPayments(Map<String, Payment> payments) {
        this.payments = payments;
    }

}

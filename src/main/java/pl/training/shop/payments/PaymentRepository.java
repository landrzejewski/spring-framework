package pl.training.shop.payments;

import java.util.HashMap;
import java.util.Map;

public class PaymentRepository {

    private Map<String, Payment> payments = new HashMap<>();

    public Payment save(Payment payment) {
        payments.put(payment.getId(), payment);
        return payment;
    }

    public void setPayments(Map<String, Payment> payments) {
        this.payments = payments;
    }

}

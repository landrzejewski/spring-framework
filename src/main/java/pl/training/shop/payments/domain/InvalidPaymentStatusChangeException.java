package pl.training.shop.payments.domain;

public class InvalidPaymentStatusChangeException extends RuntimeException {

    private final PaymentStatus currentStatus;
    private final PaymentStatus requestedStatus;

    public InvalidPaymentStatusChangeException(PaymentStatus currentStatus, PaymentStatus requestedStatus) {
        this.currentStatus = currentStatus;
        this.requestedStatus = requestedStatus;
    }

    public PaymentStatus getCurrentStatus() {
        return currentStatus;
    }

    public PaymentStatus getRequestedStatus() {
        return requestedStatus;
    }

}

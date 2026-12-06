package pl.training.shop.payments.adapters.web;

import pl.training.shop.commons.data.validation.Money;

import java.util.Objects;

public class PaymentRequestViewModel {

    @Money(minValue = 10)
    private String value;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PaymentRequestViewModel that)) {
            return false;
        }
        return Objects.equals(getValue(), that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getValue());
    }

    @Override
    public String toString() {
        return "PaymentRequestViewModel(value=" + getValue() + ")";
    }

}

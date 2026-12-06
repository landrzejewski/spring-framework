
package pl.training.shop.payments.adapters.web;

import java.io.Serializable;
import java.util.Objects;

public class PaymentViewModel implements Serializable {

    private String value;
    private String status;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PaymentViewModel that)) {
            return false;
        }
        return Objects.equals(getValue(), that.getValue())
                && Objects.equals(getStatus(), that.getStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getValue(), getStatus());
    }

    @Override
    public String toString() {
        return "PaymentViewModel(value=" + getValue() + ", status=" + getStatus() + ")";
    }

}

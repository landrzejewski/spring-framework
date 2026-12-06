package pl.training.shop.payments.adapters.rest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import pl.training.shop.commons.data.validation.Base;
import pl.training.shop.commons.data.validation.Extended;
import pl.training.shop.commons.data.validation.Money;

import java.util.Objects;

public class PaymentRequestDto {

    @Min(value = 1, groups = {Base.class, Extended.class})
    private Long id;
    @Pattern(regexp = "\\d+ [A-Z]{2,}", groups = Base.class)
    @NotBlank(groups = Base.class)
    @Money(groups = Extended.class)
    private String value;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
        if (!(other instanceof PaymentRequestDto that)) {
            return false;
        }
        return Objects.equals(getId(), that.getId())
                && Objects.equals(getValue(), that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getValue());
    }

    @Override
    public String toString() {
        return "PaymentRequestDto(id=" + getId() + ", value=" + getValue() + ")";
    }

}

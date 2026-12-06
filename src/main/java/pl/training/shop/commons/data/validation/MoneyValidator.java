package pl.training.shop.commons.data.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

public class MoneyValidator implements ConstraintValidator<Money, String> {

    private double minValue;

    @Override
    public void initialize(Money money) {
        minValue = money.minValue();
    }

    @Override
    public boolean isValid(String text, ConstraintValidatorContext context) {
        boolean isValid;
        try {
            var amount = pl.training.shop.payments.domain.Money.parse(text).amount();
            isValid = amount.compareTo(BigDecimal.valueOf(minValue)) >= 0;
        } catch (Exception e) {
            return false;
        }
        return isValid;
    }

}

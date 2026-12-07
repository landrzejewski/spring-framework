package pl.training.shop.payments.adapters.rest;

import org.springframework.core.convert.converter.Converter;
import pl.training.shop.payments.domain.PaymentStatus;

// Konwerter używany przy wiązaniu parametrów żądania (@RequestParam, @PathVariable) - pozwala przyjmować status
// niezależnie od wielkości liter (?status=started). Niepoprawna wartość -> 400 (MethodArgumentTypeMismatchException).
// Rejestracja: WebConfiguration.addFormatters (Spring Boot rejestruje też automatycznie beany typu Converter).
public class PaymentStatusConverter implements Converter<String, PaymentStatus> {

    @Override
    public PaymentStatus convert(String source) {
        return PaymentStatus.valueOf(source.trim().toUpperCase());
    }

}

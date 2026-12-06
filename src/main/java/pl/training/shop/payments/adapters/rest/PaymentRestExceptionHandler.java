package pl.training.shop.payments.adapters.rest;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pl.training.shop.commons.web.ExceptionDto;
import pl.training.shop.commons.web.RestExceptionResponseBuilder;
import pl.training.shop.payments.domain.PaymentNotFoundException;

import java.util.Locale;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice(basePackageClasses = PaymentRestExceptionHandler.class)
public class PaymentRestExceptionHandler {

    private final RestExceptionResponseBuilder exceptionResponseBuilder;

    public PaymentRestExceptionHandler(RestExceptionResponseBuilder exceptionResponseBuilder) {
        this.exceptionResponseBuilder = exceptionResponseBuilder;
    }

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ExceptionDto> onPaymentNotFound(PaymentNotFoundException paymentNotFoundException, Locale locale) {
        return exceptionResponseBuilder.build(paymentNotFoundException, NOT_FOUND, locale);
    }

}

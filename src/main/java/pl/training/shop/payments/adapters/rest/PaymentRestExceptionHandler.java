package pl.training.shop.payments.adapters.rest;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pl.training.shop.commons.web.ExceptionDto;
import pl.training.shop.commons.web.RestExceptionResponseBuilder;
import pl.training.shop.payments.domain.InvalidPaymentStatusChangeException;
import pl.training.shop.payments.domain.PaymentNotFoundException;

import java.net.URI;
import java.util.Locale;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice(basePackageClasses = PaymentRestExceptionHandler.class)
public class PaymentRestExceptionHandler {

    private static final URI INVALID_STATUS_CHANGE_TYPE = URI.create("https://training.pl/problems/invalid-payment-status-change");

    private final RestExceptionResponseBuilder exceptionResponseBuilder;

    public PaymentRestExceptionHandler(RestExceptionResponseBuilder exceptionResponseBuilder) {
        this.exceptionResponseBuilder = exceptionResponseBuilder;
    }

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ExceptionDto> onPaymentNotFound(PaymentNotFoundException paymentNotFoundException, Locale locale) {
        return exceptionResponseBuilder.build(paymentNotFoundException, NOT_FOUND, locale);
    }

    // ProblemDetail (RFC 9457) - standardowy format opisu błędu (Content-Type: application/problem+json)
    // z polami type, title, status, detail, instance oraz dowolnymi dodatkowymi właściwościami.
    // Można go zwrócić bezpośrednio z metody @ExceptionHandler (lub jako treść ResponseEntity).
    @ExceptionHandler(InvalidPaymentStatusChangeException.class)
    public ProblemDetail onInvalidPaymentStatusChange(InvalidPaymentStatusChangeException exception, Locale locale) {
        var currentStatus = exception.getCurrentStatus().name();
        var requestedStatus = exception.getRequestedStatus().name();
        var detail = exceptionResponseBuilder.getLocalizedMessage(exception, locale, currentStatus, requestedStatus);
        var problemDetail = ProblemDetail.forStatusAndDetail(CONFLICT, detail);
        problemDetail.setType(INVALID_STATUS_CHANGE_TYPE);
        problemDetail.setTitle("Invalid payment status change");
        problemDetail.setProperty("currentStatus", currentStatus);
        problemDetail.setProperty("requestedStatus", requestedStatus);
        return problemDetail;
    }

}

package pl.training.shop.payments.adapters.rest;

import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.training.shop.commons.web.RestExceptionResponseBuilder;
import pl.training.shop.payments.domain.InvalidPaymentStatusChangeException;
import pl.training.shop.payments.domain.PaymentNotFoundException;

import java.net.URI;
import java.util.Locale;

import static org.springframework.core.Ordered.HIGHEST_PRECEDENCE;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Order(HIGHEST_PRECEDENCE)
@RestControllerAdvice("pl.training.shop.payments.adapters.rest")
public class PaymentRestExceptionHandler {

    private static final URI INVALID_STATUS_CHANGE_TYPE = URI.create("https://training.pl/problems/invalid-payment-status-change");

    private final RestExceptionResponseBuilder responseBuilder;

    public PaymentRestExceptionHandler(RestExceptionResponseBuilder responseBuilder) {
        this.responseBuilder = responseBuilder;
    }

    // ProblemDetail (RFC 9457) - standardowy format opisu błędu (Content-Type: application/problem+json)
    // z polami type, title, status, detail, instance oraz dowolnymi dodatkowymi właściwościami.
    // Można go zwrócić bezpośrednio z metody @ExceptionHandler (lub jako treść ResponseEntity).
    @ExceptionHandler(PaymentNotFoundException.class)
    public ProblemDetail onPaymentNotFound(PaymentNotFoundException paymentNotFoundException, Locale locale) {
        return responseBuilder.build(paymentNotFoundException, NOT_FOUND, locale);
    }

    @ExceptionHandler(InvalidPaymentStatusChangeException.class)
    public ProblemDetail onInvalidPaymentStatusChange(InvalidPaymentStatusChangeException exception, Locale locale) {
        var currentStatus = exception.getCurrentStatus().name();
        var requestedStatus = exception.getRequestedStatus().name();
        var problemDetail = responseBuilder.build(exception, CONFLICT, locale, currentStatus, requestedStatus);
        problemDetail.setType(INVALID_STATUS_CHANGE_TYPE);
        problemDetail.setTitle("Invalid payment status change");
        problemDetail.setProperty("currentStatus", currentStatus);
        problemDetail.setProperty("requestedStatus", requestedStatus);
        return problemDetail;
    }

}

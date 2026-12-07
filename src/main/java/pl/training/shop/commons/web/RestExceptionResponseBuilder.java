package pl.training.shop.commons.web;

import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.util.Locale;

// Tworzy opis błędu w formacie ProblemDetail (RFC 9457) - treść (detail) pobierana z MessageSource
// w języku klienta, kluczem jest prosta nazwa klasy wyjątku (np. PaymentNotFoundException)
@Component
public class RestExceptionResponseBuilder {

    private static final String DEFAULT_DESCRIPTION = "Unknown error";

    private final MessageSource messageSource;

    public RestExceptionResponseBuilder(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public ProblemDetail build(Exception exception, HttpStatusCode status, Locale locale, Object... arguments) {
        return ProblemDetail.forStatusAndDetail(status, getLocalizedMessage(exception, locale, arguments));
    }

    public String getLocalizedMessage(Exception exception, Locale locale, Object... arguments) {
        var key = exception.getClass().getSimpleName();
        return messageSource.getMessage(key, arguments, DEFAULT_DESCRIPTION, locale);
    }

}

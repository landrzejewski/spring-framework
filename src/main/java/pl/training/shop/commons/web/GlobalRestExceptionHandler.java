package pl.training.shop.commons.web;

import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import pl.training.shop.commons.data.validation.ValidationExceptionMapper;

import java.util.Locale;
import java.util.logging.Logger;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

// Spójna obsługa błędów - wszystkie odpowiedzi w formacie ProblemDetail (RFC 9457, Content-Type: application/problem+json).
// ResponseEntityExceptionHandler obsługuje standardowe wyjątki Spring MVC z właściwym statusem, m.in.:
// niepoprawny JSON (400), brak/błędny typ parametru (400), naruszenie ograniczeń (400), nieznana ścieżka (404),
// nieobsługiwana metoda HTTP (405), nieakceptowalny/nieobsługiwany typ treści (406/415), nieobsługiwana wersja API (400),
// ResponseStatusException/ErrorResponseException (status z wyjątku). Wyjątki aplikacji - metody @ExceptionHandler.
// Zakres ograniczony do kontrolerów REST - aplikacja zawiera też widoki HTML, dla których przeglądarka powinna dostawać
// strony błędów, a nie JSON. Konsekwencja: błędy zgłaszane przed wyborem kontrolera (nieznana ścieżka, nieobsługiwana
// metoda HTTP lub wersja API) obsługuje domyślny mechanizm Spring Boot (/error).
@ControllerAdvice(annotations = RestController.class)
public class GlobalRestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = Logger.getLogger(GlobalRestExceptionHandler.class.getName());

    private final RestExceptionResponseBuilder responseBuilder;
    private final ValidationExceptionMapper validationExceptionMapper;

    public GlobalRestExceptionHandler(RestExceptionResponseBuilder responseBuilder, ValidationExceptionMapper validationExceptionMapper) {
        this.responseBuilder = responseBuilder;
        this.validationExceptionMapper = validationExceptionMapper;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail onException(Exception exception, Locale locale) {
        log.info("Exception: " + exception.getClass().getName());
        return responseBuilder.build(exception, INTERNAL_SERVER_ERROR, locale);
    }

    // Wyjątki obsługiwane przez klasę bazową nie mogą mieć własnych metod @ExceptionHandler (niejednoznaczne mapowanie),
    // zamiast tego nadpisujemy odpowiednie metody - tu: zlokalizowany opis z listą błędów walidacji

    @Override // walidacja treści żądania (@Valid/@Validated @RequestBody)
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        var errors = validationExceptionMapper.getValidationErrors(exception);
        var problemDetail = responseBuilder.build(exception, status, LocaleContextHolder.getLocale(), errors);
        return handleExceptionInternal(exception, problemDetail, headers, status, request);
    }

    @Override // walidacja parametrów metody kontrolera (np. @Min/@Max na @RequestParam)
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException exception, HttpHeaders headers,
                                                                            HttpStatusCode status, WebRequest request) {
        var errors = validationExceptionMapper.getValidationErrors(exception);
        var problemDetail = responseBuilder.build(exception, status, LocaleContextHolder.getLocale(), errors);
        return handleExceptionInternal(exception, problemDetail, headers, status, request);
    }

}

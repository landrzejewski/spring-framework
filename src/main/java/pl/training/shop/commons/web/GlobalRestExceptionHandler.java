package pl.training.shop.commons.web;

import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import pl.training.shop.commons.data.validation.ValidationExceptionMapper;

import java.util.Locale;
import java.util.logging.Logger;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

// ResponseEntityExceptionHandler - obsługa standardowych wyjątków Spring MVC z właściwym statusem 4xx/5xx
// i treścią w formacie ProblemDetail (RFC 9457), m.in.:
// niepoprawny JSON (400), brak parametru/nagłówka (400), błędny typ parametru (400), naruszenie ograniczeń
// parametrów metody (400), nieobsługiwana metoda HTTP (405), nieakceptowalny/nieobsługiwany typ treści (406/415),
// ResponseStatusException/ErrorResponseException (status z wyjątku).
// Bez tej klasy bazowej wszystkie te przypadki trafiałyby do onException i kończyły się błędem 500.
// Treści ProblemDetail można lokalizować przez MessageSource (klucze problemDetail.<nazwa klasy wyjątku>).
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
    public ResponseEntity<ExceptionDto> onException(Exception exception, Locale locale) {
        log.info("Exception: " + exception.getClass().getName());
        return responseBuilder.build(exception, INTERNAL_SERVER_ERROR, locale);
    }

    // Wyjątki obsługiwane przez klasę bazową nie mogą mieć własnych metod @ExceptionHandler (niejednoznaczne mapowanie),
    // zamiast tego nadpisujemy odpowiednią metodę - tu zachowujemy dotychczasowy format odpowiedzi (ExceptionDto)
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        var errors = validationExceptionMapper.getValidationErrors(exception);
        var description = responseBuilder.getLocalizedMessage(exception, LocaleContextHolder.getLocale(), errors);
        return ResponseEntity.badRequest()
                .body(new ExceptionDto(description));
    }

}

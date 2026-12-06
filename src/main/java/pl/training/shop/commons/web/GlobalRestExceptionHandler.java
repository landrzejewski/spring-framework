package pl.training.shop.commons.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import pl.training.shop.commons.data.validation.ValidationExceptionMapper;

import java.util.Locale;
import java.util.logging.Logger;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@ControllerAdvice(annotations = RestController.class)
public class GlobalRestExceptionHandler {

    private static final Logger log = Logger.getLogger(GlobalRestExceptionHandler.class.getName());

    private final RestExceptionResponseBuilder responseBuilder;
    private final ValidationExceptionMapper mapper;

    public GlobalRestExceptionHandler(RestExceptionResponseBuilder responseBuilder, ValidationExceptionMapper mapper) {
        this.responseBuilder = responseBuilder;
        this.mapper = mapper;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDto> onException(Exception exception, Locale locale) {
        log.warning("Exception: " + exception.getClass().getName());
        exception.printStackTrace();
        return responseBuilder.build(exception, INTERNAL_SERVER_ERROR, locale);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionDto> onMethodArgumentNotValidException(MethodArgumentNotValidException methodArgumentNotValidException, Locale locale) {
        var validationErrors = mapper.getValidationErrors(methodArgumentNotValidException);
        var description = responseBuilder.getLocalizedMessage(methodArgumentNotValidException, locale, validationErrors);
        return responseBuilder.build(description, BAD_REQUEST);
    }

}

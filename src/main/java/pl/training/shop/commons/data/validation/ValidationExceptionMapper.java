package pl.training.shop.commons.data.validation;

import org.mapstruct.Mapper;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import static java.util.stream.Collectors.joining;

@Mapper(componentModel = "spring")
public interface ValidationExceptionMapper {

    String KEY_VALUE_SEPARATOR = " ";
    String DELIMITER = ", ";

    default String getValidationErrors(MethodArgumentNotValidException methodArgumentNotValidException) {
        return methodArgumentNotValidException.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getField() + KEY_VALUE_SEPARATOR + fieldError.getDefaultMessage())
                .collect(joining(DELIMITER));
    }

    default String getValidationErrors(HandlerMethodValidationException handlerMethodValidationException) {
        return handlerMethodValidationException.getParameterValidationResults()
                .stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> result.getMethodParameter().getParameterName() + KEY_VALUE_SEPARATOR + error.getDefaultMessage()))
                .collect(joining(DELIMITER));
    }

}

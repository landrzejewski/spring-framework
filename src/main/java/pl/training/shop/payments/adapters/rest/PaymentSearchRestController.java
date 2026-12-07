package pl.training.shop.payments.adapters.rest;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.training.shop.commons.data.PageDefinition;
import pl.training.shop.commons.data.ResultPage;
import pl.training.shop.commons.web.ExceptionDto;
import pl.training.shop.payments.domain.Payment;
import pl.training.shop.payments.domain.PaymentNotFoundException;
import pl.training.shop.payments.domain.PaymentSearch;
import pl.training.shop.payments.domain.PaymentStatus;

import java.time.Duration;

@RequestMapping("api/payments")
@RestController
public class PaymentSearchRestController {

    private static final String ID_PATTERN = "{id:\\w{8}-\\w{4}-\\w{4}-\\w{4}-\\w{12}}";

    private final PaymentSearch paymentSearch;
    private final RestPaymentModelMapper mapper;

    public PaymentSearchRestController(PaymentSearch paymentSearch, RestPaymentModelMapper mapper) {
        this.paymentSearch = paymentSearch;
        this.mapper = mapper;
    }

    // Wersjonowanie API (Spring Framework 7) - wersja z nagłówka API-Version (zob. WebConfiguration),
    // ta sama ścieżka obsługiwana przez różne metody w zależności od wersji
    @GetMapping(path = ID_PATTERN, version = "1.0")
    public ResponseEntity<PaymentDto> getById(@PathVariable String id) {
        var payment = paymentSearch.getById(id);
        return withCaching(payment).body(mapper.toDto(payment));
    }

    // "2.0+" - wersja 2.0 i wszystkie kolejne (dopóki nie pojawi się nowsza implementacja)
    @GetMapping(path = ID_PATTERN, version = "2.0+")
    public ResponseEntity<PaymentDtoV2> getByIdV2(@PathVariable String id) {
        var payment = paymentSearch.getById(id);
        return withCaching(payment).body(mapper.toDtoV2(payment));
    }

    // ETag + If-None-Match: Spring sam porównuje wartości i zwraca 304 Not Modified (bez treści) dla GET/HEAD,
    // Cache-Control - informacja dla klientów/pośredników, jak długo odpowiedź może być przechowywana w cache
    private ResponseEntity.BodyBuilder withCaching(Payment payment) {
        return ResponseEntity.ok()
                .eTag(PaymentETag.of(payment))
                .cacheControl(CacheControl.maxAge(Duration.ofSeconds(30)).cachePrivate());
    }

    // Walidacja parametrów metody (@Min, @Max) - wbudowana w Spring MVC, błąd -> 400 (HandlerMethodValidationException),
    // status konwertowany przez PaymentStatusConverter (niepoprawna wartość -> 400)
    @GetMapping
    public ResponseEntity<ResultPage<PaymentDto>> searchPayments(
            @RequestParam(required = false, defaultValue = "0") @Min(0) int pageNumber,
            @RequestParam(required = false, defaultValue = "5") @Min(1) @Max(100) int pageSize,
            @RequestParam PaymentStatus status) {
        var resultPage = paymentSearch.getByStatus(status, new PageDefinition(pageNumber, pageSize))
                .map(mapper::toDto);
        return ResponseEntity.ok(resultPage);
    }

   /*@ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ExceptionDto> onPaymentNotFound(PaymentNotFoundException paymentNotFoundException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ExceptionDto("Payment not found"));
    }*/

}

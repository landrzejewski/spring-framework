package pl.training.shop.payments.adapters.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pl.training.shop.commons.data.Page;
import pl.training.shop.commons.data.ResultPage;
import pl.training.shop.commons.data.validation.Base;
import pl.training.shop.commons.web.LocationUri;
import pl.training.shop.payments.domain.Payment;
import pl.training.shop.payments.domain.PaymentStatus;
import pl.training.shop.payments.ports.PaymentService;

import java.time.Duration;

import static org.springframework.http.HttpHeaders.IF_MATCH;
import static org.springframework.http.HttpStatus.PRECONDITION_FAILED;
import static pl.training.shop.payments.domain.PaymentStatus.STARTED;

@RequestMapping("/api/payments")
@RestController
// Pełni rolę adaptera, analogicznie jak na warstwie utrwalania
public class PaymentRestController {

    private static final String ID_PATTERN = "{id:\\w{8}-\\w{4}-\\w{4}-\\w{4}-\\w{12}}";

    private final PaymentService paymentService;
    private final PaymentRestMapper mapper;

    public PaymentRestController(PaymentService paymentService, PaymentRestMapper mapper) {
        this.paymentService = paymentService;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<PaymentDto> process(@RequestBody /*@Valid*/ @Validated(Base.class) PaymentRequestDto paymentRequestDto) {
        var paymentRequest = mapper.toDomain(paymentRequestDto);
        var payment = paymentService.process(paymentRequest);
        var paymentDto = mapper.toDto(payment);
        var locationUri = LocationUri.fromRequestWith(paymentDto.getId());
        return ResponseEntity.created(locationUri)
                .body(paymentDto);
    }

    // Wersjonowanie API (Spring Framework 7) - wersja z nagłówka API-Version (zob. WebConfiguration),
    // ta sama ścieżka obsługiwana przez różne metody w zależności od wersji
    @GetMapping(path = ID_PATTERN, version = "1.0")
    public ResponseEntity<PaymentDto> getById(@PathVariable String id) {
        var payment = paymentService.getById(id);
        return withCaching(payment).body(mapper.toDto(payment));
    }

    // "2.0+" - wersja 2.0 i wszystkie kolejne (dopóki nie pojawi się nowsza implementacja)
    @GetMapping(path = ID_PATTERN, version = "2.0+")
    public ResponseEntity<PaymentDtoV2> getByIdV2(@PathVariable String id) {
        var payment = paymentService.getById(id);
        return withCaching(payment).body(mapper.toDtoV2(payment));
    }

    // ETag + If-None-Match: Spring sam porównuje wartości i zwraca 304 Not Modified (bez treści) dla GET/HEAD,
    // Cache-Control - informacja dla klientów/pośredników, jak długo odpowiedź może być przechowywana w cache
    private ResponseEntity.BodyBuilder withCaching(Payment payment) {
        return ResponseEntity.ok()
                .eTag(PaymentETag.of(payment))
                .cacheControl(CacheControl.maxAge(Duration.ofSeconds(30)).cachePrivate());
    }

    // Walidacja parametrów metody (@Min, @Max) - wbudowana w Spring MVC, błąd -> 400 (HandlerMethodValidationException)
    @GetMapping("started")
    public ResponseEntity<ResultPage<PaymentDto>> getStartedPayments(
            @RequestParam(required = false, defaultValue = "0") @Min(0) int pageNumber,
            @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) int pageSize
    ) {
        var resultPage = paymentService.getByStatus(STARTED, new Page(pageNumber, pageSize));
        var resultPageDto = mapper.toDto(resultPage);
        return ResponseEntity.ok(resultPageDto);
    }

    // Status konwertowany przez PaymentStatusConverter - bez rozróżniania wielkości liter (niepoprawna wartość -> 400)
    @GetMapping
    public ResponseEntity<ResultPage<PaymentDto>> searchPayments(
            @RequestParam(required = false, defaultValue = "0") @Min(0) int pageNumber,
            @RequestParam(required = false, defaultValue = "10") @Min(1) @Max(100) int pageSize,
            @RequestParam PaymentStatus status) {
        var resultPage = paymentService.getByStatus(status, new Page(pageNumber, pageSize));
        return ResponseEntity.ok(mapper.toDto(resultPage));
    }

    // PATCH - częściowa aktualizacja zasobu (tu: zmiana statusu)
    // - 200 OK + nowa reprezentacja i ETag,
    // - 404 Not Found - brak płatności, 409 Conflict - niedozwolona zmiana statusu (ProblemDetail),
    // - 412 Precondition Failed - nagłówek If-Match nie odpowiada aktualnej wersji zasobu (ktoś zmienił go wcześniej)
    @PatchMapping(ID_PATTERN)
    public ResponseEntity<PaymentDto> changeStatus(@PathVariable String id,
                                                   @Valid @RequestBody PaymentStatusChangeDto statusChangeDto,
                                                   @RequestHeader(name = IF_MATCH, required = false) String ifMatch) {
        var currentPayment = paymentService.getById(id);
        if (!PaymentETag.matches(ifMatch, currentPayment)) {
            throw new ResponseStatusException(PRECONDITION_FAILED, "Payment has been modified, fetch the current version");
        }
        var payment = paymentService.changeStatus(id, statusChangeDto.status());
        return ResponseEntity.ok()
                .eTag(PaymentETag.of(payment))
                .body(mapper.toDto(payment));
    }

    // DELETE - usunięcie zasobu: 204 No Content (brak treści odpowiedzi), 404 Not Found gdy zasób nie istnieje
    @DeleteMapping(ID_PATTERN)
    public ResponseEntity<Void> delete(@PathVariable String id) {
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }

   /*
   @ExceptionHandler(PaymentNotFoundException.class)
    public ProblemDetail onPaymentNotFound(PaymentNotFoundException paymentNotFoundException) {
        return ProblemDetail.forStatusAndDetail(NOT_FOUND, "Payment not found");
    }
    */

}

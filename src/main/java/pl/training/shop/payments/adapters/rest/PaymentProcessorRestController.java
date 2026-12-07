package pl.training.shop.payments.adapters.rest;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreFilter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pl.training.shop.commons.data.validation.Base;
import pl.training.shop.commons.web.LocationUri;
import pl.training.shop.payments.domain.PaymentProcessor;
import pl.training.shop.payments.domain.PaymentSearch;

import static org.springframework.http.HttpHeaders.IF_MATCH;
import static org.springframework.http.HttpStatus.PRECONDITION_FAILED;

@RequestMapping("api/payments")
@RestController
public class PaymentProcessorRestController {

    private static final String ID_PATTERN = "{id:\\w{8}-\\w{4}-\\w{4}-\\w{4}-\\w{12}}";

    private final PaymentProcessor paymentProcessor;
    private final PaymentSearch paymentSearch;
    private final RestPaymentModelMapper mapper;

    public PaymentProcessorRestController(PaymentProcessor paymentProcessor, PaymentSearch paymentSearch, RestPaymentModelMapper mapper) {
        this.paymentProcessor = paymentProcessor;
        this.paymentSearch = paymentSearch;
        this.mapper = mapper;
    }


    // @Secured("ROLE_MANAGER")
    // @RolesAllowed("MANAGER")
    // @PreAuthorize("#paymentRequestDto.id > 100")
    // @PostAuthorize("returnObject.statusCode != 201")
    // @PreFilter("filterObject.owner == authentication.name")
    // @PostFilter("filterObject.owner == authentication.name")
    @PostMapping
    public ResponseEntity<PaymentDto> process(/*@Valid*/ @Validated(Base.class) @RequestBody PaymentRequestDto paymentRequestDto) {
        var paymentRequest = mapper.toDomain(paymentRequestDto);
        var payment = paymentProcessor.process(paymentRequest);
        var locationUri = LocationUri.fromRequestWith(payment.getId());
        return ResponseEntity.created(locationUri)
                .body(mapper.toDto(payment));
    }

    // PATCH - częściowa aktualizacja zasobu (tu: zmiana statusu)
    // - 200 OK + nowa reprezentacja i ETag,
    // - 404 Not Found - brak płatności, 409 Conflict - niedozwolona zmiana statusu (ProblemDetail),
    // - 412 Precondition Failed - nagłówek If-Match nie odpowiada aktualnej wersji zasobu (ktoś zmienił go wcześniej)
    @PatchMapping(ID_PATTERN)
    public ResponseEntity<PaymentDto> changeStatus(@PathVariable String id,
                                                   @Valid @RequestBody PaymentStatusChangeDto statusChangeDto,
                                                   @RequestHeader(name = IF_MATCH, required = false) String ifMatch) {
        var currentPayment = paymentSearch.getById(id);
        if (!PaymentETag.matches(ifMatch, currentPayment)) {
            throw new ResponseStatusException(PRECONDITION_FAILED, "Payment has been modified, fetch the current version");
        }
        var payment = paymentProcessor.changeStatus(id, statusChangeDto.status());
        return ResponseEntity.ok()
                .eTag(PaymentETag.of(payment))
                .body(mapper.toDto(payment));
    }

    // DELETE - usunięcie zasobu: 204 No Content (brak treści odpowiedzi), 404 Not Found gdy zasób nie istnieje
    @DeleteMapping(ID_PATTERN)
    public ResponseEntity<Void> delete(@PathVariable String id) {
        paymentProcessor.delete(id);
        return ResponseEntity.noContent().build();
    }

}

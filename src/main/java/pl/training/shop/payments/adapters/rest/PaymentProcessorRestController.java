package pl.training.shop.payments.adapters.rest;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.training.shop.commons.data.validation.Base;
import pl.training.shop.commons.web.LocationUri;
import pl.training.shop.payments.domain.PaymentProcessor;

@RequestMapping("api/payments")
@RestController
public class PaymentProcessorRestController {

    private final PaymentProcessor paymentProcessor;
    private final RestPaymentModelMapper mapper;

    public PaymentProcessorRestController(PaymentProcessor paymentProcessor, RestPaymentModelMapper mapper) {
        this.paymentProcessor = paymentProcessor;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<PaymentDto> process(/*@Valid*/ @Validated(Base.class) @RequestBody PaymentRequestDto paymentRequestDto) {
        var paymentRequest = mapper.toDomain(paymentRequestDto);
        var payment = paymentProcessor.process(paymentRequest);
        var locationUri = LocationUri.fromRequestWith(payment.getId());
        return ResponseEntity.created(locationUri)
                .body(mapper.toDto(payment));
    }

}

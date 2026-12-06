package pl.training.shop.payments.adapters.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

// @JsonTest - "slice" do testowania serializacji/deserializacji JSON z konfiguracją Jacksona aplikacji
// (JsonMapper, moduły, spring.jackson.*). JacksonTester udostępnia asercje AssertJ dla JSON.
@JsonTest
class PaymentDtoJsonTest {

    @Autowired
    private JacksonTester<PaymentDto> paymentJson;
    @Autowired
    private JacksonTester<PaymentRequestDto> paymentRequestJson;

    @Test
    void given_payment_dto_when_serialize_then_returns_json_with_iso_8601_timestamp() throws Exception {
        var paymentDto = new PaymentDto();
        paymentDto.setId("4828124d-e43e-4f59-a5f6-3cbfecc9898f");
        paymentDto.setValue("1000.00 PLN");
        paymentDto.setTimestamp(Instant.parse("2026-01-01T10:00:00Z"));
        paymentDto.setStatus("STARTED");

        var json = paymentJson.write(paymentDto);

        assertThat(json).extractingJsonPathStringValue("$.timestamp").isEqualTo("2026-01-01T10:00:00Z");
        assertThat(json).isEqualToJson("""
                {
                  "id": "4828124d-e43e-4f59-a5f6-3cbfecc9898f",
                  "value": "1000.00 PLN",
                  "timestamp": "2026-01-01T10:00:00Z",
                  "status": "STARTED"
                }
                """); // porównanie "lenient" - kolejność pól nie ma znaczenia
    }

    @Test
    void given_json_when_deserialize_then_returns_payment_request_dto() throws Exception {
        var paymentRequest = paymentRequestJson.parseObject("""
                { "id": 1, "value": "100 PLN" }
                """);

        assertThat(paymentRequest.getId()).isEqualTo(1L);
        assertThat(paymentRequest.getValue()).isEqualTo("100 PLN");
    }

}

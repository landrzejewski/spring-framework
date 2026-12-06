package pl.training.shop.payments.adapters.persistence.mongo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static pl.training.shop.payments.PaymentsSqlFixtures.*;

// @DataMongoTest - "slice" ładujący tylko konfigurację Spring Data MongoDB (dokumenty, repozytoria, MongoTemplate).
// @ServiceConnection na polu z kontenerem - Spring Boot sam konfiguruje połączenie (bez @DynamicPropertySource).
@DataMongoTest
@Testcontainers(disabledWithoutDocker = true)
@Tag("integration")
class MongoPaymentRepositoryTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:9");

    @Autowired
    private MongoPaymentRepository repository;
    @Autowired
    private MongoTemplate mongoTemplate;

    // W przeciwieństwie do @DataJpaTest nie ma tu automatycznego rollbacku - dane przygotowujemy/czyścimy sami
    @BeforeEach
    void beforeEach() {
        repository.deleteAll();
        repository.saveAll(List.of(
                createDocument(STARTED_PLN_PAYMENT_ID, 100, "STARTED"),
                createDocument(COMPLETED_PLN_PAYMENT_ID, 200, "COMPLETED"),
                createDocument(COMPLETED_EUR_PAYMENT_ID, 200, "COMPLETED")
        ));
    }

    @Test
    void given_documents_when_find_by_status_then_returns_requested_page() {
        var page = repository.findByStatus("COMPLETED", PageRequest.of(0, 1));
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(1);
    }

    @Test
    void given_documents_when_find_with_value_then_returns_projections() {
        var page = repository.findCompletedWithValue(200, PageRequest.of(0, 10));
        assertThat(page.getContent())
                .extracting(PaymentProjection::getId)
                .containsExactlyInAnyOrder(COMPLETED_PLN_PAYMENT_ID, COMPLETED_EUR_PAYMENT_ID);
    }

    @Test
    void given_documents_when_count_using_mongo_template_then_returns_number_of_matching_documents() {
        var query = new Query(where("status").is("COMPLETED"));
        assertThat(mongoTemplate.count(query, PaymentDocument.class)).isEqualTo(2);
    }

    private PaymentDocument createDocument(String id, double value, String status) {
        var document = new PaymentDocument();
        document.setId(id);
        document.setValue(value);
        document.setCurrencyCode("PLN");
        document.setTimestamp(Instant.now());
        document.setStatus(status);
        return document;
    }

}

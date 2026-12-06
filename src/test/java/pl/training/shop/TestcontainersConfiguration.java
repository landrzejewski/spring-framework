package pl.training.shop;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

// Kontenery zdefiniowane jako beany Springa (cykl życia kontenera = cykl życia kontekstu).
// @ServiceConnection rejestruje ConnectionDetails (JdbcConnectionDetails, MongoConnectionDetails),
// które mają pierwszeństwo przed spring.datasource.* / spring.mongodb.* z application.yml.
// Konfigurację wykorzystują:
// - testy integracyjne (przez @IntegrationTest lub @Import(TestcontainersConfiguration.class)),
// - TestApplication - uruchomienie aplikacji lokalnie bez docker compose.
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    public PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:19-alpine");
    }

    @Bean
    @ServiceConnection
    public MongoDBContainer mongoContainer() {
        return new MongoDBContainer("mongo:9");
    }

}

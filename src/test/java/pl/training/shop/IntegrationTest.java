package pl.training.shop;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Własna (złożona) adnotacja - Spring Test obsługuje meta-adnotacje, więc zamiast powtarzać
// ten sam zestaw adnotacji w każdej klasie, używamy @IntegrationTest.
// Dodatkowa korzyść: wszystkie klasy z identyczną konfiguracją współdzielą jeden kontekst
// (context caching) - kontekst i kontenery są tworzone tylko raz dla całego przebiegu testów.
// Uwaga: @MockitoBean, @TestBean, inne @ActiveProfiles itp. zmieniają klucz cache i tworzą nowy kontekst.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@EnabledIfDockerAvailable // test jest pomijany, gdy Docker nie jest dostępny
@Tag("integration")       // pozwala uruchamiać/wykluczać grupę: mvn test -Dgroups=integration / -DexcludedGroups=integration
public @interface IntegrationTest {
}

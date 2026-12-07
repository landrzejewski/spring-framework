# Docker
docker compose up

# Podman
podman run --name postgres -d -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=admin -e POSTGRES_DB=payments -p 5432:5432 docker.io/library/postgres:19-alpine

https://miro.com/app/board/uXjVMkTkdFk=/?share_link_id=160430500267
https://stackoverflow.com/questions/30549489/what-is-this-spring-jpa-open-in-view-true-property-in-spring-boot
https://www.restapitutorial.com

# Testy

Uruchamianie:
- wszystkie testy: `mvn test` (testy z Testcontainers wymagają Dockera, bez niego są automatycznie pomijane)
- tylko szybkie testy (bez Dockera): `mvn test -DexcludedGroups=integration`
- tylko testy integracyjne: `mvn test -Dgroups=integration`
- aplikacja z bazami w kontenerach (zamiast docker compose): `mvn spring-boot:test-run` lub klasa `TestApplication` z IDE

Przykłady (src/test/java/pl/training/shop):

| Klasa | Co pokazuje |
|-------|-------------|
| `payments/domain/MoneyTest` | JUnit bez Springa: `@ParameterizedTest` (`@CsvSource`, `@ValueSource`, `@MethodSource`), AssertJ |
| `payments/domain/PaymentProcessorTest` | test jednostkowy z Mockito (`@Mock`, `MockitoExtension`) |
| `payments/domain/UuidPaymentIdGeneratorTest` | `@Nested`, `@DisplayName`, własny matcher Hamcrest |
| `payments/PaymentsConfigurationTest` | `ApplicationContextRunner` - testowanie konfiguracji/beanów bez `@SpringBootTest` |
| `commons/aop/MinLengthAspectTest` | `@SpringJUnitConfig` (czysty Spring, bez Boot), AOP, `@MockitoBean`, `@TestConstructor` |
| `payments/adapters/persistence/jpa/JpaPaymentRepositoryTest` | `@DataJpaTest`, `@ActiveProfiles`, `@AutoConfigureTestDatabase(replace = NONE)` (H2 z profilu test) |
| `payments/adapters/persistence/jpa/JpaPaymentRepositorySqlTest` | `@Sql` (klasa/metoda, `statements`), `@SqlMergeMode`, `TestEntityManager`, `JdbcTestUtils`, `@BeforeTransaction`/`@AfterTransaction`, rollback |
| `payments/adapters/persistence/jpa/JpaPaymentRepositoryPostgresTest` | Testcontainers (PostgreSQL), `@Container`, `@DynamicPropertySource` |
| `payments/adapters/persistence/mongo/MongoPaymentRepositoryTest` | `@DataMongoTest`, Testcontainers (MongoDB), `@ServiceConnection` |
| `payments/adapters/rest/PaymentRestControllerTest` | `@WebMvcTest`, `MockMvcTester` (AssertJ), `@MockitoBean`, `ArgumentCaptor`, `@Nested`, `@TestPropertySource`, i18n, walidacja, CSRF, `ProblemDetail`, ETag (304/412), wersjonowanie API, PATCH/DELETE |
| `payments/adapters/rest/PaymentRestAdapterTest` | `@WebMvcTest` z klasycznym `MockMvc` i `@TestConfiguration` |
| `payments/adapters/rest/PaymentDtoJsonTest` | `@JsonTest`, `JacksonTester` |
| `payments/adapters/web/PaymentWebControllerTest` | testy widoków Thymeleaf: model, błędy formularza, przekierowania, atrybuty flash |
| `security/SecurityIntegrationTest` | `httpBasic`, `formLogin`, `@WithUserDetails`, `@WithMockUser`, `@RecordApplicationEvents`, `OutputCaptureExtension` |
| `payments/integration/PaymentRestAdapterIntegrationTest` | pełny kontekst z `@Transactional` (rollback) |
| `payments/integration/PaymentsEndToEndTest` | serwer na losowym porcie, `RestTestClient`, `@TestBean`, `@MockitoSpyBean`, `@Sql(executionPhase = AFTER_TEST_METHOD)` |
| `IntegrationTest` | własna meta-adnotacja + współdzielenie kontekstu (context caching) |
| `TestcontainersConfiguration`, `TestApplication` | kontenery jako beany z `@ServiceConnection`, uruchamianie aplikacji z kontenerami |


# Przykłady REST/MVC (żądania w client.http)

- metody i kody HTTP: POST (201 + Location), PATCH - częściowa aktualizacja (200, 409), DELETE (204, 404) - `PaymentRestController`
- obsługa błędów REST: odpowiedzi w formacie `ProblemDetail` (RFC 9457, application/problem+json) z opisem z MessageSource,
  wyjątki aplikacji - `PaymentRestExceptionHandler`, standardowe wyjątki Spring MVC (400, 415, ...)
  - `GlobalRestExceptionHandler extends ResponseEntityExceptionHandler` (zakres: kontrolery REST, strony HTML bez zmian)
- żądania warunkowe i cache: `ETag` + `If-None-Match` (304), `If-Match` (412), `Cache-Control` - `PaymentETag`, `PaymentRestController`
- wersjonowanie API (Spring Framework 7): nagłówek `API-Version`, `@GetMapping(version = ...)`, nagłówki Deprecation/Sunset - `WebConfiguration`
- walidacja parametrów metod (`@Min`, `@Max` na `@RequestParam`) i konwersja parametrów (`PaymentStatusConverter`)
- `WebMvcConfigurer`: interceptory (`RequestTimeInterceptor`), konwertery, wersjonowanie - `WebConfiguration`, CORS - `SecurityConfiguration`
- dokumentacja OpenAPI (springdoc): /v3/api-docs, /swagger-ui.html

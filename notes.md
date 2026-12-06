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
| `payments/adapters/rest/PaymentRestControllerTest` | `@WebMvcTest`, `MockMvcTester` (AssertJ), `@MockitoBean`, `ArgumentCaptor`, `@Nested`, `@TestPropertySource`, i18n, walidacja, CSRF |
| `payments/adapters/rest/PaymentRestAdapterTest` | `@WebMvcTest` z klasycznym `MockMvc` i `@TestConfiguration` |
| `payments/adapters/rest/PaymentDtoJsonTest` | `@JsonTest`, `JacksonTester` |
| `payments/adapters/web/PaymentWebControllerTest` | testy widoków Thymeleaf: model, błędy formularza, przekierowania, atrybuty flash |
| `security/SecurityIntegrationTest` | `httpBasic`, `formLogin`, `@WithUserDetails`, `@WithMockUser`, `@RecordApplicationEvents`, `OutputCaptureExtension` |
| `payments/integration/PaymentRestAdapterIntegrationTest` | pełny kontekst z `@Transactional` (rollback) |
| `payments/integration/PaymentsEndToEndTest` | serwer na losowym porcie, `RestTestClient`, `@TestBean`, `@MockitoSpyBean`, `@Sql(executionPhase = AFTER_TEST_METHOD)` |
| `IntegrationTest` | własna meta-adnotacja + współdzielenie kontekstu (context caching) |
| `TestcontainersConfiguration`, `TestApplication` | kontenery jako beany z `@ServiceConnection`, uruchamianie aplikacji z kontenerami |

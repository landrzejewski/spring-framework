- dodawanie
- usuwanie
- aktualizacja
- wyszukiwanie po nazwisku
- pobieranie wielu ze stronicowaniem

- walidacja
- obsługa błędów

# Przykłady REST/MVC (żądania w clinet.http)

- metody i kody HTTP: POST (201 + Location), PATCH - częściowa aktualizacja (200, 409), DELETE (204, 404) - `PaymentProcessorRestController`
- obsługa błędów: wszystkie odpowiedzi w formacie `ProblemDetail` (RFC 9457, application/problem+json) z opisem z MessageSource,
  wyjątki aplikacji - `PaymentRestExceptionHandler`, standardowe wyjątki Spring MVC (400, 404, 405, 415, ...)
  - `GlobalRestExceptionHandler extends ResponseEntityExceptionHandler`
- żądania warunkowe i cache: `ETag` + `If-None-Match` (304), `If-Match` (412), `Cache-Control` - `PaymentETag`, `PaymentSearchRestController`
- wersjonowanie API (Spring Framework 7): nagłówek `API-Version`, `@GetMapping(version = ...)`, nagłówki Deprecation/Sunset - `WebConfiguration`
- walidacja parametrów metod (`@Min`, `@Max` na `@RequestParam`) i konwersja parametrów (`PaymentStatusConverter`)
- `WebMvcConfigurer`: CORS, interceptory (`RequestTimeInterceptor`), konwertery - `WebConfiguration`
- dokumentacja OpenAPI (springdoc): /v3/api-docs, /swagger-ui.html

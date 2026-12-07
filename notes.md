# Docker
docker compose up

# Podman
podman run --name postgres -d -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=admin -e POSTGRES_DB=payments -p 5432:5432 docker.io/library/postgres:15

https://miro.com/app/board/uXjVMkTkdFk=/?share_link_id=160430500267
https://stackoverflow.com/questions/30549489/what-is-this-spring-jpa-open-in-view-true-property-in-spring-boot
https://www.restapitutorial.com


# Przykłady REST/MVC (żądania w client.http)

- metody i kody HTTP: POST (201 + Location), PATCH - częściowa aktualizacja (200, 409), DELETE (204, 404) - `PaymentRestController`
- obsługa błędów REST: odpowiedzi w formacie `ProblemDetail` (RFC 9457, application/problem+json) z opisem z MessageSource,
  wyjątki aplikacji - `PaymentRestExceptionHandler`, standardowe wyjątki Spring MVC (400, 415, ...)
  - `GlobalRestExceptionHandler extends ResponseEntityExceptionHandler` (zakres: kontrolery REST, strony HTML bez zmian)
- żądania warunkowe i cache: `ETag` + `If-None-Match` (304), `If-Match` (412), `Cache-Control` - `PaymentETag`, `PaymentRestController`
- wersjonowanie API (Spring Framework 7): nagłówek `API-Version`, `@GetMapping(version = ...)`, nagłówki Deprecation/Sunset - `WebConfiguration`
- walidacja parametrów metod (`@Min`, `@Max` na `@RequestParam`) i konwersja parametrów (`PaymentStatusConverter`)
- `WebMvcConfigurer`: interceptory (`RequestTimeInterceptor`), konwertery, wersjonowanie - `WebConfiguration`, CORS - `ApplicationConfiguration`
- dokumentacja OpenAPI (springdoc): /v3/api-docs, /swagger-ui.html

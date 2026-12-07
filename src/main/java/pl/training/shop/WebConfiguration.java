package pl.training.shop;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.accept.StandardApiVersionDeprecationHandler;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pl.training.shop.commons.web.RequestTimeInterceptor;
import pl.training.shop.payments.adapters.rest.PaymentStatusConverter;

import java.net.URI;
import java.time.ZonedDateTime;

import static org.springframework.http.HttpHeaders.ETAG;
import static org.springframework.http.HttpHeaders.LOCATION;

// WebMvcConfigurer - punkt rozszerzeń Spring MVC (dodaje się do autokonfiguracji Spring Boot, nie zastępuje jej)
@Configuration
public class WebConfiguration implements WebMvcConfigurer {

    public static final String API_VERSION_HEADER = "API-Version";

    // Wersjonowanie API (Spring Framework 7): skąd odczytać wersję (nagłówek, parametr, segment ścieżki, typ mediów),
    // obsługiwane wersje, wersja domyślna (gdy klient jej nie poda) oraz informacja o wycofywaniu wersji -
    // odpowiedzi dla wersji 1.0 zawierają nagłówki Deprecation, Sunset i Link (RFC 9745, RFC 8594).
    // Alternatywa bez kodu: właściwości spring.mvc.apiversion.* w application.yml
    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        var deprecationHandler = new StandardApiVersionDeprecationHandler();
        deprecationHandler.configureVersion("1.0")
                .setDeprecationDate(ZonedDateTime.parse("2026-12-01T00:00:00Z"))
                .setSunsetDate(ZonedDateTime.parse("2027-06-30T00:00:00Z"))
                .setDeprecationLink(URI.create("https://training.pl/api/payments/migration-to-v2"));
        configurer.useRequestHeader(API_VERSION_HEADER)
                .addSupportedVersions("1.0", "2.0")
                .setDefaultVersion("1.0")
                .setDeprecationHandler(deprecationHandler);
    }

    // CORS - dostęp do API z aplikacji przeglądarkowych z innych domen; exposedHeaders - nagłówki odpowiedzi,
    // które JavaScript może odczytać (np. Location po utworzeniu zasobu, ETag do żądań warunkowych)
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:4200")
                .allowedMethods("GET", "POST", "PATCH", "DELETE")
                .allowedHeaders("*")
                .exposedHeaders(LOCATION, ETAG)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new RequestTimeInterceptor())
                .addPathPatterns("/api/**");
    }

    // Konwertery i formatery używane przy wiązaniu parametrów żądania (@RequestParam, @PathVariable, ...)
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new PaymentStatusConverter());
    }

    // Opis API dla OpenAPI/Swagger (springdoc): dokumentacja - /v3/api-docs, interfejs - /swagger-ui.html
    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payments API")
                        .description("Payments processing and search")
                        .version("2.0"));
    }

}

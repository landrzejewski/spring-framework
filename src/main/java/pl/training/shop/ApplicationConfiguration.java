package pl.training.shop;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.springframework.http.HttpHeaders.ETAG;
import static org.springframework.http.HttpHeaders.LOCATION;

//@EnableMongoRepositories
//@EnableJpaRepositories(repositoryImplementationPostfix = "Impl")
@Configuration
public class ApplicationConfiguration implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
       registry.addMapping("/api/**") // "/**" - wszystkie ścieżki pod /api (także /api/payments/{id})
               .allowedOrigins("http://localhost:4200")
               .allowedHeaders("*")
               .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE")
               .exposedHeaders(LOCATION, ETAG); // nagłówki odpowiedzi dostępne dla JavaScript
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("").setViewName("index");
        registry.addViewController("index.html").setViewName("index");
    }

}

package pl.training.shop.payments.adapters.persistence.jpa;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

// @EnableJpaAuditing - włącza audyt encji (@CreatedDate, @LastModifiedDate, @CreatedBy, @LastModifiedBy)
@EnableJpaAuditing
@Configuration
public class JpaConfiguration {

    // Dostarcza "autora" zmian dla @CreatedBy/@LastModifiedBy,
    // w aplikacji z Spring Security byłaby to np. nazwa użytkownika z SecurityContextHolder
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.of("system");
    }

}

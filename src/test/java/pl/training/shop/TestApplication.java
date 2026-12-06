package pl.training.shop;

import org.springframework.boot.SpringApplication;

// Uruchomienie aplikacji w trybie deweloperskim z bazami w kontenerach (Testcontainers zamiast docker compose):
// - z IDE: uruchomić metodę main tej klasy
// - z Maven: mvn spring-boot:test-run
public class TestApplication {

    public static void main(String[] args) {
        SpringApplication.from(Application::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }

}

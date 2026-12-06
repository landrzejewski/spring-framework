package pl.training.shop.security;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pl.training.shop.security.jwt.JwtService;

import java.util.Set;
import java.util.logging.Logger;

@Component
public class SecrityInintializer implements ApplicationRunner {

    private static final Logger log = Logger.getLogger(SecrityInintializer.class.getName());

    private final JpaUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public SecrityInintializer(JpaUserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.findByUsername("jan").isEmpty()) {
            var user = UserEntity.builder()
                    .username("jan")
                    .password(passwordEncoder.encode("123"))
                    .enabled(true)
                    .verified(true)
                    .roles("ROLE_ADMIN,ROLE_USER")
                    .build();
            userRepository.save(user);
        }
        var token = jwtService.createToken("jan", Set.of("ROLE_ADMIN"));
        log.info("JWT Token: " + token);
    }

}

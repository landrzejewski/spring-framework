package pl.training.shop.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import pl.training.shop.IntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Test integracyjny bezpieczeństwa na pełnym kontekście aplikacji (prawdziwa SecurityConfiguration,
// użytkownicy w bazie PostgreSQL w kontenerze, użytkownik "jan" tworzony przez SecurityInitializer).
// @RecordApplicationEvents - rejestrowanie zdarzeń publikowanych w kontekście w trakcie testu (ApplicationEvents),
// OutputCaptureExtension - przechwytywanie System.out/System.err (np. logów) jako CapturedOutput.
@IntegrationTest
@RecordApplicationEvents
@ExtendWith(OutputCaptureExtension.class)
class SecurityIntegrationTest {

    private static final String CURRENT_USER_URI = "/api/users/me";
    private static final String USERNAME = "jan";
    private static final String PASSWORD = "123";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ApplicationEvents events;

    @Test
    void given_valid_credentials_when_authenticate_with_http_basic_then_returns_current_user() throws Exception {
        mockMvc.perform(get(CURRENT_USER_URI).with(httpBasic(USERNAME, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(USERNAME))
                .andExpect(jsonPath("$.email").value("jan@training.pl"));
        assertThat(events.stream(AuthenticationSuccessEvent.class)).hasSize(1);
    }

    @Test
    void given_invalid_password_when_authenticate_with_http_basic_then_returns_unauthorized() throws Exception {
        mockMvc.perform(get(CURRENT_USER_URI).with(httpBasic(USERNAME, "invalid")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Description", "Invalid credentials")) // nagłówek z CustomEntryPoint
                .andExpect(unauthenticated());
        assertThat(events.stream(AuthenticationFailureBadCredentialsEvent.class)).hasSize(1);
    }

    @Test
    void given_valid_credentials_when_form_login_then_redirects_to_home_page() throws Exception {
        mockMvc.perform(formLogin("/login.html").user(USERNAME).password(PASSWORD)) // formLogin dodaje też token CSRF
                .andExpect(redirectedUrl("/index.html"))
                .andExpect(authenticated().withUsername(USERNAME).withRoles("ADMIN"));
    }

    @Test
    void given_invalid_credentials_when_form_login_then_redirects_to_login_page_with_error() throws Exception {
        mockMvc.perform(formLogin("/login.html").user(USERNAME).password("invalid"))
                .andExpect(redirectedUrl("/login.html?error"))
                .andExpect(unauthenticated());
    }

    // @WithUserDetails - użytkownik ładowany przez UserDetailsService aplikacji (tu JpaUserDetailsService - z bazy),
    // w odróżnieniu od @WithMockUser, który tworzy "sztucznego" użytkownika
    @WithUserDetails(USERNAME)
    @Test
    void given_user_loaded_from_database_when_get_current_user_then_returns_user_and_logs_authentication(CapturedOutput output) throws Exception {
        mockMvc.perform(get(CURRENT_USER_URI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_ADMIN"));
        assertThat(output).contains("Authentication: "); // log z SecurityContextLoggingFilter
    }

    @WithMockUser(roles = "USER")
    @Test
    void given_user_without_admin_role_when_get_payments_then_returns_forbidden() throws Exception {
        mockMvc.perform(get("/api/payments/started"))
                .andExpect(status().isForbidden());
    }

}

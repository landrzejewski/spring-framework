package pl.training.shop.payments.adapters.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import pl.training.shop.commons.data.validation.ValidationExceptionMapper;
import pl.training.shop.commons.web.RestExceptionResponseBuilder;
import pl.training.shop.payments.PaymentsFixtures;
import pl.training.shop.payments.domain.Payment;
import pl.training.shop.payments.ports.PaymentService;

import static org.hamcrest.core.Is.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.training.shop.payments.PaymentsFixtures.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pl.training.shop.payments.domain.PaymentStatus.STARTED;

@WithMockUser(roles = "ADMIN")
@WebMvcTest(value = PaymentRestController.class)
@AutoConfigureMockMvc
@ExtendWith(SpringExtension.class)
class PaymentRestAdapterTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private PaymentService paymentService;
    @MockitoBean
    private PaymentRestMapper mapper;

    @TestConfiguration
    static class TestConfig {

        @Bean
        public RestExceptionResponseBuilder responseBuilder(MessageSource messageSource) {
            return new RestExceptionResponseBuilder(messageSource);
        }

        @Bean
        public ValidationExceptionMapper validationExceptionMapper() {
            return Mappers.getMapper(ValidationExceptionMapper.class);
        }

       /*@Bean
        public WebSecurityCustomizer webSecurityCustomizer() {
            return web -> web.ignoring().anyRequest();
        }*/

    }

    @BeforeEach
    void beforeEach() {
        when(paymentService.getById(PAYMENT_ID)).thenReturn(PAYMENT);
        when(mapper.toDto(any(Payment.class))).then(toDto);
    }

    @Test
    void given_payment_exists_when_get_by_id_then_returns_payment() throws Exception {
        mockMvc.perform(get("/api/payments/" + PAYMENT_ID).accept(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(PAYMENT_ID)))
                .andExpect(jsonPath("$.value", is(PAYMENT.getValue().toString())))
                .andExpect(jsonPath("$.status", is(STARTED.name())));
    }

}

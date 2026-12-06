package pl.training.shop.payments.adapters.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.training.shop.commons.data.MoneyMapperImpl;
import pl.training.shop.commons.data.validation.ValidationExceptionMapperImpl;
import pl.training.shop.commons.web.RestExceptionResponseBuilder;
import pl.training.shop.payments.ports.PaymentService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static pl.training.shop.payments.PaymentsFixtures.PAYMENT;

// Test kontrolera MVC renderującego widoki Thymeleaf (klasyczne MockMvc + ResultMatchers):
// weryfikacja nazwy widoku, modelu, błędów walidacji formularza, przekierowań i atrybutów flash.
// Uwaga: slice ładuje wszystkie klasy @ControllerAdvice z aplikacji, dlatego importujemy też ich zależności.
@WebMvcTest(PaymentWebController.class)
@Import({PaymentWebMapperImpl.class, MoneyMapperImpl.class, RestExceptionResponseBuilder.class, ValidationExceptionMapperImpl.class})
@WithMockUser(roles = "ADMIN")
class PaymentWebControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private PaymentService paymentService;

    @Test
    void given_get_request_when_show_payment_form_then_renders_form_with_default_value() throws Exception {
        mockMvc.perform(get("/payments/process"))
                .andExpect(status().isOk())
                .andExpect(view().name("payments/payment-form"))
                .andExpect(model().attribute("paymentRequest", hasProperty("value", is("100 PLN"))))
                .andExpect(content().string(containsString("value=\"100 PLN\"")));
    }

    @Test
    void given_invalid_form_when_process_then_renders_form_with_field_errors() throws Exception {
        mockMvc.perform(post("/payments/process")
                        .param("value", "abc")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("payments/payment-form"))
                .andExpect(model().attributeHasFieldErrors("paymentRequest", "value"));
        then(paymentService).should(never()).process(any());
    }

    @Test
    void given_valid_form_when_process_then_redirects_to_summary_with_flash_attribute() throws Exception {
        given(paymentService.process(any())).willReturn(PAYMENT);

        mockMvc.perform(post("/payments/process")
                        .param("value", "1000 PLN")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/payments/payment-summary"))
                .andExpect(flash().attribute("payment", hasProperty("value", is("1000.00 PLN"))));
    }

    @Test
    void given_payment_in_flash_attributes_when_show_summary_then_renders_payment() throws Exception {
        var payment = new PaymentViewModel();
        payment.setValue("1000.00 PLN");
        payment.setStatus("STARTED");

        mockMvc.perform(get("/payments/payment-summary").flashAttr("payment", payment))
                .andExpect(status().isOk())
                .andExpect(view().name("payments/payment-summary"))
                .andExpect(content().string(containsString("1000.00 PLN")));
    }

    @Test
    void given_no_payment_in_flash_attributes_when_show_summary_then_redirects_to_home_page() throws Exception {
        mockMvc.perform(get("/payments/payment-summary"))
                .andExpect(redirectedUrl("/"));
    }

}

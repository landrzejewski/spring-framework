package pl.training.shop.payments.adapters.rest;

import java.math.BigDecimal;
import java.time.Instant;

// Reprezentacja płatności w wersji 2.0 API - kwota i waluta jako osobne pola (zmiana niekompatybilna wstecz)
public record PaymentDtoV2(String id, BigDecimal amount, String currency, String status, Instant timestamp) {
}

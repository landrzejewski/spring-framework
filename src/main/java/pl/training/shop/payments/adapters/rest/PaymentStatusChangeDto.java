package pl.training.shop.payments.adapters.rest;

import jakarta.validation.constraints.NotNull;
import pl.training.shop.payments.domain.PaymentStatus;

// Treść żądania PATCH - zawiera tylko zmieniane pole (częściowa aktualizacja zasobu)
public record PaymentStatusChangeDto(@NotNull PaymentStatus status) {
}

package pl.training.shop.payments.adapters.rest;

import pl.training.shop.payments.domain.Payment;

import java.util.Objects;

// ETag - identyfikator wersji zasobu, wykorzystywany w żądaniach warunkowych:
// - GET + If-None-Match: 304 Not Modified, jeśli zasób się nie zmienił (oszczędność transferu, cache po stronie klienta)
// - PATCH/PUT/DELETE + If-Match: 412 Precondition Failed, jeśli zasób zmienił się w międzyczasie (optimistic concurrency)
// W praktyce zwykle na podstawie wersji encji (@Version), tu - skrót z pól, które mogą się zmieniać.
public final class PaymentETag {

    public static final String ANY = "*";

    private PaymentETag() {
    }

    public static String of(Payment payment) {
        var hash = Objects.hash(payment.getId(), payment.getValue(), payment.getStatus());
        return "\"" + Integer.toHexString(hash) + "\"";
    }

    public static boolean matches(String ifMatch, Payment payment) {
        return ifMatch == null || ifMatch.equals(ANY) || ifMatch.equals(of(payment));
    }

}

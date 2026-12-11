package pl.training;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

import java.util.List;
import java.util.UUID;

/**
 * 1. Nadaje tożsamość sesji (ramki CONNECT / STOMP)
 *
 * - Wymaga nagłówka username. Jeśli go brak albo jest pusty, rzuca MessageDeliveryException i połączenie zostaje odrzucone.
 * - Ustawia na sesji ChatPrincipal z losowym UUID jako nazwą. Ta nazwa nie pochodzi z username, tylko generuje ją serwer.
 *
 * Ma to znaczenie, bo convertAndSendToUser adresuje wiadomości po nazwie principala. Gdyby klient sam ją wybierał, mógłby podać cudzą nazwę i odbierać prywatne wiadomości innej osoby. Dzięki UUID każda sesja ma unikalny adres, którego nie da się przejąć. username zostaje tylko nazwą wyświetlaną: WebSockerConnectListener zapisuje oba pola w ChatUser, czyli principalName (UUID) i username.
 *
 * 2. Kontroluje, dokąd klient może wysyłać i co subskrybować
 *
 * - SEND: tylko na adresy zaczynające się od /ws/, czyli prefiks aplikacji obsługiwany przez @MessageMapping w kontrolerach. Klient nie może więc pisać prosto do brokera (/topic/..., /queue/...) z pominięciem logiki serwera, np. podszywając się pod wiadomości systemowe.
 * - SUBSCRIBE: tylko /topic/... (kanały publiczne) oraz /user/queue/... (własne kolejki użytkownika). Spring zamienia /user/queue/x na kolejkę konkretnej sesji. Zablokowana jest natomiast bezpośrednia subskrypcja /queue/..., przez którą dałoby się podsłuchiwać cudze kolejki.
 * - Oba sprawdzenia wymagają też, żeby sesja miała principala (accessor.getUser() != null). Bez udanego CONNECT nic więc nie przejdzie.
 *
 * Pozostałe komendy (DISCONNECT, UNSUBSCRIBE, heartbeaty itd.) przechodzą bez zmian.
 */
public class ChatChannelInterceptor implements ChannelInterceptor {

    private static final String USERNAME_HEADER = "username";
    private static final List<String> SEND_PREFIXES = List.of("/ws/");
    private static final List<String> SUBSCRIBE_PREFIXES = List.of("/topic/", "/user/queue/");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        switch (accessor.getCommand()) {
            case CONNECT, STOMP -> authenticate(accessor);
            case SEND -> checkDestination(accessor, SEND_PREFIXES);
            case SUBSCRIBE -> checkDestination(accessor, SUBSCRIBE_PREFIXES);
            default -> {
            }
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        var username = accessor.getFirstNativeHeader(USERNAME_HEADER);
        if (username == null || username.isBlank()) {
            throw new MessageDeliveryException("Header '%s' is required".formatted(USERNAME_HEADER));
        }
        // the principal name is the address used by convertAndSendToUser, so it must be unique and not chosen by the client
        accessor.setUser(new ChatPrincipal(UUID.randomUUID().toString()));
    }

    private void checkDestination(StompHeaderAccessor accessor, List<String> allowedPrefixes) {
        var destination = accessor.getDestination();
        if (accessor.getUser() == null || destination == null || allowedPrefixes.stream().noneMatch(destination::startsWith)) {
            throw new MessageDeliveryException("%s to %s is not allowed".formatted(accessor.getCommand(), destination));
        }
    }

}

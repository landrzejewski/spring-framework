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
 * Assigns a server-generated identity to every STOMP session and restricts which destinations
 * clients may use: SEND only to application destinations (handled by controllers), SUBSCRIBE only
 * to public topics and to the client's own user destinations.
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

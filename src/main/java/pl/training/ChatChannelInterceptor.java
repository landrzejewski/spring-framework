package pl.training;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public class ChatChannelInterceptor implements ChannelInterceptor {

    private static final List<String> SEND_PREFIXES = List.of("/ws/");
    private static final Pattern SUBSCRIBE_DESTINATION = Pattern.compile("/(topic|user/queue)/[\\w-]+");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        switch (accessor.getCommand()) {
            case CONNECT, STOMP -> checkAuthenticated(accessor);
            case SEND -> checkDestination(accessor, destination -> SEND_PREFIXES.stream().anyMatch(destination::startsWith));
            case SUBSCRIBE -> checkDestination(accessor, destination -> SUBSCRIBE_DESTINATION.matcher(destination).matches());
            default -> {
            }
        }
        return message;
    }

    private void checkAuthenticated(StompHeaderAccessor accessor) {
        if (accessor.getUser() == null) {
            throw new MessageDeliveryException("Authentication required");
        }
    }

    private void checkDestination(StompHeaderAccessor accessor, Predicate<String> isAllowed) {
        var destination = accessor.getDestination();
        if (accessor.getUser() == null || destination == null || !isAllowed.test(destination)) {
            throw new MessageDeliveryException("%s to %s is not allowed".formatted(accessor.getCommand(), destination));
        }
    }

}

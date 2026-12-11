package pl.training;

import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.web.socket.messaging.AbstractSubProtocolEvent;

import java.util.Map;

public class WebSocketUtils {

    private static final String SIMP_CONNECT_MESSAGE_HEADER = "simpConnectMessage";
    private static final String SESSION_DESTINATION_SUFFIX = "-user";

    /**
     * The broker destination behind /user{destination} of one session: Spring translates the client's
     * SUBSCRIBE /user/queue/messages into /queue/messages-user{session id}. Sending there reaches that session
     * on whichever instance it is connected to, as every instance relays to the same broker.
     */
    public static String sessionDestination(String destination, String sessionId) {
        return destination + SESSION_DESTINATION_SUFFIX + sessionId;
    }

    public static String getSocketId(AbstractSubProtocolEvent event) {
        return stompHeaderAccessor(event).getSessionId();
    }

    public static Map<String, Object> getAttributes(AbstractSubProtocolEvent event) {
        return stompHeaderAccessor(event).getSessionAttributes();
    }

    public static Map<String, Object> getNativeAttributes(AbstractSubProtocolEvent event) {
        var simpConnectMessage = getStompMessage(event);
        return StompHeaderAccessor.wrap(simpConnectMessage).getSessionAttributes();
    }

    public static String getNativeHeader(AbstractSubProtocolEvent event, String headerName) {
        var simpConnectMessage = event.getMessage();
        return StompHeaderAccessor.wrap(simpConnectMessage).getFirstNativeHeader(headerName);
    }

    private static StompHeaderAccessor stompHeaderAccessor(AbstractSubProtocolEvent event) {
        return StompHeaderAccessor.wrap(event.getMessage());
    }

    private static Message<?> getStompMessage(AbstractSubProtocolEvent event) {
        return (Message<?>) stompHeaderAccessor(event).getHeader(SIMP_CONNECT_MESSAGE_HEADER);
    }

}

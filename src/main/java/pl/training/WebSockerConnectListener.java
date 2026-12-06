package pl.training;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;

import java.util.logging.Logger;

import static pl.training.WebSocketUtils.getNativeHeader;
import static pl.training.WebSocketUtils.getSocketId;

@Component
public class WebSockerConnectListener {

    private static final Logger log = Logger.getLogger(WebSockerConnectListener.class.getName());

    private static final String USERNAME_HEADER = "username";
    private static final String CLIENT_ID_HEADER = "clientId";
    private static final String PRIVATE_CLIENT_ID_HEADER = "privateClientId";

    private final SystemMessageSender sender;
    private final InMemoryChatUserRepository repository;

    public WebSockerConnectListener(SystemMessageSender sender, InMemoryChatUserRepository repository) {
        this.sender = sender;
        this.repository = repository;
    }

    @Async
    @EventListener
    public void onConnect(SessionConnectEvent event) {
        var socketId = getSocketId(event);
        var username = getNativeHeader(event, USERNAME_HEADER);
        var clientId = getNativeHeader(event, CLIENT_ID_HEADER);
        var privateClientId = getNativeHeader(event, PRIVATE_CLIENT_ID_HEADER);
        var user = new ChatUser(clientId, privateClientId, username, new UserStatus(true, false));
        repository.put(socketId, user);
        log.info("Socket with id: %s is connected (username: %s)".formatted(socketId, username));
        sender.sendToAll("User %s is connected".formatted(user.username()));
    }

}

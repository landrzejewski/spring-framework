package pl.training;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;

import java.util.logging.Logger;

import static pl.training.UserStatus.defaultStatus;
import static pl.training.WebSocketUtils.getNativeHeader;
import static pl.training.WebSocketUtils.getSocketId;

@Component
public class WebSockerConnectListener {

    private static final Logger log = Logger.getLogger(WebSockerConnectListener.class.getName());

    private static final String USERNAME_HEADER = "username";

    private final SystemMessageSender sender;
    private final InMemoryChatUserRepository repository;

    public WebSockerConnectListener(SystemMessageSender sender, InMemoryChatUserRepository repository) {
        this.sender = sender;
        this.repository = repository;
    }

    @Async
    @EventListener
    public void onConnect(SessionConnectEvent event) {
        var principal = event.getUser();
        if (principal == null) {
            return;
        }
        var socketId = getSocketId(event);
        var username = getNativeHeader(event, USERNAME_HEADER);
        var user = new ChatUser(principal.getName(), username, defaultStatus());
        repository.put(user);
        log.info("Socket with principalName: %s is connected (username: %s, user principalName: %s)".formatted(socketId, username, user.principalName()));
        sender.sendToAll("User %s is connected".formatted(user.username()));
    }

}

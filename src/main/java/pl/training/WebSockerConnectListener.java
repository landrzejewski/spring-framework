package pl.training;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;

import java.util.logging.Logger;

import static pl.training.UserStatus.defaultStatus;
import static pl.training.WebSocketUtils.getSocketId;

@Component
public class WebSockerConnectListener {

    private static final Logger log = Logger.getLogger(WebSockerConnectListener.class.getName());

    private final SystemMessageSender sender;
    private final RedisChatUserRepository repository;

    public WebSockerConnectListener(SystemMessageSender sender, RedisChatUserRepository repository) {
        this.sender = sender;
        this.repository = repository;
    }

    @Async
    @EventListener
    public void onConnect(SessionConnectEvent event) {
        // the principal authenticated by Spring Security during the handshake; its name is the login
        var principal = event.getUser();
        if (principal == null) {
            return;
        }
        var socketId = getSocketId(event);
        var user = new ChatUser(principal.getName(), principal.getName(), defaultStatus());
        var isFirstSession = repository.addSession(user, socketId);
        log.info("Socket with id: %s is connected (username: %s)".formatted(socketId, user.username()));
        if (isFirstSession) {
            sender.sendToAll("User %s is connected".formatted(user.username()));
        }
    }

}

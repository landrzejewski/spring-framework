package pl.training;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.logging.Logger;

import static pl.training.WebSocketUtils.getSocketId;

@Component
public class WebSockerDisconnectListener {

    private static final Logger log = Logger.getLogger(WebSockerDisconnectListener.class.getName());

    private final SystemMessageSender sender;
    private final InMemoryChatUserRepository repository;

    public WebSockerDisconnectListener(SystemMessageSender sender, InMemoryChatUserRepository repository) {
        this.sender = sender;
        this.repository = repository;
    }

    @Async
    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        var principal = event.getUser();
        if (principal == null) {
            return;
        }
        var socketId = getSocketId(event);
        repository.remove(principal.getName())
                .ifPresent(user -> {
                    sender.sendUserList();
                    log.info("Socket with principalName: %s is disconnected (username: %s)".formatted(socketId, user.username()));
                    sender.sendToAll("User %s is disconnected".formatted(user.username()));
                });
    }

}

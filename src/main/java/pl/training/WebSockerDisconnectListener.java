package pl.training;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.logging.Logger;

@Component
public class WebSockerDisconnectListener {

    private static final Logger log = Logger.getLogger(WebSockerDisconnectListener.class.getName());

    private final SystemMessageSender sender;
    private final RedisChatUserRepository repository;

    public WebSockerDisconnectListener(SystemMessageSender sender, RedisChatUserRepository repository) {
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
        var socketId = event.getSessionId();
        log.info("Socket with id: %s is disconnected (username: %s)".formatted(socketId, principal.getName()));
        // the event may come twice for one session, and the user may still have other sessions open
        repository.removeSession(principal.getName(), socketId)
                .ifPresent(user -> {
                    sender.sendUserList();
                    sender.sendToAll("User %s is disconnected".formatted(user.username()));
                });
    }

}

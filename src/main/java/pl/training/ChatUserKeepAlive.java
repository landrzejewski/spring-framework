package pl.training;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ChatUserKeepAlive {

    private final RedisChatUserRepository repository;
    private final SystemMessageSender sender;

    public ChatUserKeepAlive(RedisChatUserRepository repository, SystemMessageSender sender) {
        this.repository = repository;
        this.sender = sender;
    }

    // well within RedisChatUserRepository.TTL (30 s), so a live session never expires
    @Scheduled(fixedRate = 10_000)
    public void keepAlive() {
        // refresh first, so this instance never removes its own users
        var restoredUsers = repository.refreshLocalSessions();
        var removedUsers = repository.removeExpiredUsers();
        // users of a crashed instance leave without a DISCONNECT and restored users reappear without any client message,
        // so nobody else would resend the list
        if (restoredUsers > 0 || removedUsers > 0) {
            sender.sendUserList();
        }
    }

}

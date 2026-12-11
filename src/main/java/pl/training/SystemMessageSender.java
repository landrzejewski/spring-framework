package pl.training;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import static pl.training.WebSocketUtils.sessionDestination;

@Component
public class SystemMessageSender {

    private static final String SYSTEM_SENDER = "System";

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisChatUserRepository repository;

    @Value("${main-topic}")
    private String mainTopic;
    @Value("${user-list-topic}")
    private String userListTopic;
    @Value("${time-queue}")
    private String timeQueue;

    public SystemMessageSender(SimpMessagingTemplate messagingTemplate, RedisChatUserRepository repository) {
        this.messagingTemplate = messagingTemplate;
        this.repository = repository;
    }

    public void sendToAll(String text) {
        var message = ChatMessage.builder()
                .sender(SYSTEM_SENDER)
                .text(text)
                .build();
        messagingTemplate.convertAndSend(mainTopic, message);
    }

    public void sendUserList() {
        var chatUsers = repository.getVisibleUsers();
        messagingTemplate.convertAndSend(userListTopic, chatUsers);
    }

    @Scheduled(fixedRate = 1_000)
    public void sendTimestamp() {
        var localSessionIds = repository.getLocalSessionIds();
        if (localSessionIds.isEmpty()) {
            return;
        }
        var serverTime = new ServerTime();
        // every instance serves only the sessions connected to it, so each session gets the time once
        localSessionIds.forEach(sessionId -> messagingTemplate.convertAndSend(sessionDestination(timeQueue, sessionId), serverTime));
    }

    public void setMainTopic(String mainTopic) {
        this.mainTopic = mainTopic;
    }

    public void setUserListTopic(String userListTopic) {
        this.userListTopic = userListTopic;
    }

    public void setTimeQueue(String timeQueue) {
        this.timeQueue = timeQueue;
    }

}

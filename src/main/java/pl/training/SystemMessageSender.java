package pl.training;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SystemMessageSender {

    private static final String SYSTEM_SENDER = "System";

    private final SimpMessagingTemplate messagingTemplate;
    private final InMemoryChatUserRepository repository;

    @Value("${main-topic}")
    private String mainTopic;
    @Value("${user-list-topic}")
    private String userListTopic;
    @Value("${time-queue}")
    private String timeQueue;

    public SystemMessageSender(SimpMessagingTemplate messagingTemplate, InMemoryChatUserRepository repository) {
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
        var connectedUsers = repository.getConnectedUsers();
        if (connectedUsers.isEmpty()) {
            return;
        }
        var serverTime = new ServerTime();
        // delivered to /user/queue/time of each connected session only
        connectedUsers.forEach(user -> messagingTemplate.convertAndSendToUser(user.principalName(), timeQueue, serverTime));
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

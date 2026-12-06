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
    @Value("${time-topic}")
    private String timeTopic;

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
        var chatUsers = repository.getAll().stream()
                .filter(user -> user.status().isVisible())
                .toList();
        messagingTemplate.convertAndSend(userListTopic, chatUsers);
    }

    @Scheduled(fixedRate = 1_000)
    public void sendTimestamp() {
        messagingTemplate.convertAndSend(timeTopic, new ServerTime());
    }

    public void setMainTopic(String mainTopic) {
        this.mainTopic = mainTopic;
    }

    public void setUserListTopic(String userListTopic) {
        this.userListTopic = userListTopic;
    }

    public void setTimeTopic(String timeTopic) {
        this.timeTopic = timeTopic;
    }

}

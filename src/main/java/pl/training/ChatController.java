package pl.training;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Instant;
import java.util.HashSet;
import java.util.logging.Logger;

@Controller
public class ChatController {

    private static final Logger log = Logger.getLogger(ChatController.class.getName());

    private final InMemoryChatUserRepository repository;
    private final SimpMessagingTemplate messagingTemplate;
    private final SystemMessageSender sender;

    @Value("${main-topic}")
    private String mainTopic;
    @Value("${private-queue}")
    private String privateQueue;

    public ChatController(InMemoryChatUserRepository repository, SimpMessagingTemplate messagingTemplate, SystemMessageSender sender) {
        this.repository = repository;
        this.messagingTemplate = messagingTemplate;
        this.sender = sender;
    }

    @MessageMapping("/chat")
    public void onMessage(ChatMessage chatMessage, Principal principal) {
        repository.get(principal.getName()).ifPresent(author -> {
            // the sender is taken from the session identity, never from the payload
            var message = ChatMessage.builder()
                    .sender(author.username())
                    .recipients(chatMessage.getRecipients())
                    .text(chatMessage.getText())
                    .timestamp(Instant.now())
                    .build();
            if (message.isBroadcast()) {
                messagingTemplate.convertAndSend(mainTopic, message);
            } else {
                var principalNames = new HashSet<String>();
                principalNames.add(author.principalName());
                repository.findByIds(message.getRecipients())
                        .forEach(user -> principalNames.add(user.principalName()));
                // delivered to /user/queue/messages of each user's own session(s)
                principalNames.forEach(userId -> messagingTemplate.convertAndSendToUser(userId, privateQueue, message));
            }
        });
    }

    @MessageMapping("/user-status")
    public void onUserUpdate(UserStatus userStatus, Principal principal) {
        repository.updateStatus(principal.getName(), userStatus);
        sender.sendUserList();
    }

    public void setMainTopic(String mainTopic) {
        this.mainTopic = mainTopic;
    }

    public void setPrivateQueue(String privateQueue) {
        this.privateQueue = privateQueue;
    }

    /*@MessageMapping("/chat")
    @SendTo("/main")
    public ChatMessage onMessage(ChatMessage message) {
        return message.withTimestamp(Instant.now());
    }*/

}

package pl.training;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.util.logging.Logger;

@Controller
public class ChatController {

    private static final Logger log = Logger.getLogger(ChatController.class.getName());

    private final InMemoryChatUserRepository repository;
    private final SimpMessagingTemplate messagingTemplate;
    private final SystemMessageSender sender;

    @Value("${main-topic}")
    private String mainTopic;
    @Value("${private-topic-prefix}")
    private String privateTopicPrefix;

    public ChatController(InMemoryChatUserRepository repository, SimpMessagingTemplate messagingTemplate, SystemMessageSender sender) {
        this.repository = repository;
        this.messagingTemplate = messagingTemplate;
        this.sender = sender;
    }

    @MessageMapping("/chat")
    public void onMessage(ChatMessage chatMessage, @Header("simpSessionId") String socketId, SimpMessageHeaderAccessor headerAccessor) {
        // var attributes = headerAccessor.getSessionAttributes();
        var message = chatMessage.withTimestamp(Instant.now());
        if (message.isBroadcast()) {
            messagingTemplate.convertAndSend(mainTopic, message);
        } else {
            repository.get(socketId)
                    .ifPresent(user -> sendMessage(user, message));
            repository.findByClientIds(message.getRecipients())
                    .forEach(user -> sendMessage(user, message));
        }
    }

    private void sendMessage(ChatUser chatUser, ChatMessage chatMessage) {
        messagingTemplate.convertAndSend(privateTopicPrefix + chatUser.privateClientId(), chatMessage);
    }


    @MessageMapping("/user-status")
    public void onUserUpdate(UserStatus userStatus, @Header("simpSessionId") String sessionId) {
        repository.updateStatus(sessionId, userStatus);
        sender.sendUserList();
    }

    public void setMainTopic(String mainTopic) {
        this.mainTopic = mainTopic;
    }

    public void setPrivateTopicPrefix(String privateTopicPrefix) {
        this.privateTopicPrefix = privateTopicPrefix;
    }

    /*@MessageMapping("/chat")
    @SendTo("/main")
    public ChatMessage onMessage(ChatMessage message) {
        return message.withTimestamp(Instant.now());
    }*/

}

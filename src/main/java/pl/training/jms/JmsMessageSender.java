package pl.training.jms;

import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class JmsMessageSender {

    private final JmsTemplate jmsTemplate;

    public JmsMessageSender(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    @Scheduled(initialDelay = 5000, fixedDelay = 5000)
    public void run() throws Exception {
        // jmsTemplate.send("messages", session -> session.createObjectMessage(new MessageDto("Hello")));
        jmsTemplate.convertAndSend("messages", new MessageDto("Hello"));
    }

}

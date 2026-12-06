package pl.training.jms;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class JmsMessageListener {

    private static final Logger log = Logger.getLogger(JmsMessageListener.class.getName());

    @JmsListener(destination = "messages")
    public void onMessage(MessageDto message) {
        log.info("New JMS message: " + message);
    }

}

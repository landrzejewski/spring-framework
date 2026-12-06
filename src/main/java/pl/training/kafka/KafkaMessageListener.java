package pl.training.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class KafkaMessageListener {

    private static final Logger log = Logger.getLogger(KafkaMessageListener.class.getName());

    @KafkaListener(topics = "messages"/*, containerFactory = "kafkaListenerContainerFactory"*/)
    public void onMessage(MessageDto message) {
        log.info("New Kafka message: " + message);
    }

}

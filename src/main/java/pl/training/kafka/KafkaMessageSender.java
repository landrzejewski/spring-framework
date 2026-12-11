package pl.training.kafka;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageSender {

    private final KafkaTemplate<String, MessageDto> kafkaTemplate;

    public KafkaMessageSender(KafkaTemplate<String, MessageDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(initialDelay = 5000, fixedDelay = 5000)
    public void run() {
        kafkaTemplate.send("messages", new MessageDto("Hello"));
    }

}

package pl.training.kafka;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageSender implements ApplicationRunner {

    private final KafkaTemplate<String, MessageDto> kafkaTemplate;

    public KafkaMessageSender(KafkaTemplate<String, MessageDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        kafkaTemplate.send("messages", new MessageDto("Hello"));
    }

}

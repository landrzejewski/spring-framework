package pl.training;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("broker.relay")
public record BrokerRelayProperties(String host, int port, String login, String passcode) {
}

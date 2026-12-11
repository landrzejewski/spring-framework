package pl.training;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@EnableScheduling
@EnableWebSocketMessageBroker
@EnableConfigurationProperties(BrokerRelayProperties.class)
@Configuration
public class ApplicationConfiguration implements WebSocketMessageBrokerConfigurer {

    private final BrokerRelayProperties relay;

    public ApplicationConfiguration(BrokerRelayProperties relay) {
        this.relay = relay;
    }

    /**
     * Every instance relays its clients to the same Artemis, so /topic/... reaches clients of all instances.
     * Spring's user registry stays local to each instance: private messages for sessions on other instances are
     * addressed with the session ids kept in Redis (see WebSocketUtils.sessionDestination). Spring's shared registry
     * (setUserRegistryBroadcast) syncs only every 10 s, so a session that has just (re)connected elsewhere
     * would miss messages, and the closed one would still get them.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableStompBrokerRelay("/topic", "/queue")
                .setRelayHost(relay.host())
                .setRelayPort(relay.port())
                .setClientLogin(relay.login())
                .setClientPasscode(relay.passcode())
                .setSystemLogin(relay.login())
                .setSystemPasscode(relay.passcode());
        registry.setApplicationDestinationPrefixes("/ws");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // no setAllowedOrigins("*"): the handshake carries the login cookie, so only pages of this origin may connect
        registry.addEndpoint("/chat")
                .addInterceptors(new WebSocketHandshakeInterceptor());
                //.withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChatChannelInterceptor());
    }

}

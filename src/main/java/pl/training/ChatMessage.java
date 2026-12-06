package pl.training;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

public class ChatMessage {

    private String sender;
    private Set<String> recipients;
    private String text;
    private Instant timestamp = Instant.now();

    public ChatMessage() {
    }

    public ChatMessage(String sender, Set<String> recipients, String text, Instant timestamp) {
        this.sender = sender;
        this.recipients = recipients;
        this.text = text;
        this.timestamp = timestamp;
    }

    public boolean isBroadcast() {
        return recipients == null || recipients.isEmpty();
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public Set<String> getRecipients() {
        return recipients;
    }

    public void setRecipients(Set<String> recipients) {
        this.recipients = recipients;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public ChatMessage withTimestamp(Instant timestamp) {
        return this.timestamp == timestamp ? this : new ChatMessage(sender, recipients, text, timestamp);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ChatMessage that)) {
            return false;
        }
        return Objects.equals(getSender(), that.getSender())
                && Objects.equals(getRecipients(), that.getRecipients())
                && Objects.equals(getText(), that.getText())
                && Objects.equals(getTimestamp(), that.getTimestamp());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSender(), getRecipients(), getText(), getTimestamp());
    }

    @Override
    public String toString() {
        return "ChatMessage(sender=" + getSender()
                + ", recipients=" + getRecipients()
                + ", text=" + getText()
                + ", timestamp=" + getTimestamp()
                + ")";
    }

    public static ChatMessageBuilder builder() {
        return new ChatMessageBuilder();
    }

    public static class ChatMessageBuilder {

        private String sender;
        private Set<String> recipients;
        private String text;
        private Instant timestamp = Instant.now();

        public ChatMessageBuilder sender(String sender) {
            this.sender = sender;
            return this;
        }

        public ChatMessageBuilder recipients(Set<String> recipients) {
            this.recipients = recipients;
            return this;
        }

        public ChatMessageBuilder text(String text) {
            this.text = text;
            return this;
        }

        public ChatMessageBuilder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public ChatMessage build() {
            return new ChatMessage(sender, recipients, text, timestamp);
        }

    }

}

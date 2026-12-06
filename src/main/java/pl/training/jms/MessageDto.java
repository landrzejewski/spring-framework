package pl.training.jms;

import java.io.Serializable;
import java.util.Objects;

public class MessageDto implements Serializable {

    private String body;

    public MessageDto() {
    }

    public MessageDto(String body) {
        this.body = body;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MessageDto that)) {
            return false;
        }
        return Objects.equals(getBody(), that.getBody());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getBody());
    }

    @Override
    public String toString() {
        return "MessageDto(body=" + getBody() + ")";
    }

}

package pl.training;

import java.time.Instant;
import java.util.Objects;

public class ServerTime {

    private Instant timestamp = Instant.now();

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ServerTime that)) {
            return false;
        }
        return Objects.equals(getTimestamp(), that.getTimestamp());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTimestamp());
    }

    @Override
    public String toString() {
        return "ServerTime(timestamp=" + getTimestamp() + ")";
    }

}

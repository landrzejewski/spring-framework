package pl.training;

import org.apache.catalina.User;

public record UserStatus(boolean isVisible, boolean isBusy) {

    static UserStatus defaultStatus() {
        return new UserStatus(true, false);
    }

}

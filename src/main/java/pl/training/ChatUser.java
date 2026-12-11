package pl.training;

public record ChatUser(String principalName, String username, UserStatus status) {

    public ChatUser withStatus(UserStatus status) {
        return this.status == status ? this : new ChatUser(principalName, username, status);
    }

}

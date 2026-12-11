package pl.training;

public record ChatUser(String id, String username, UserStatus status) {

    public ChatUser withStatus(UserStatus status) {
        return this.status == status ? this : new ChatUser(id, username, status);
    }

}

package pl.training;

public record ChatUser(String clientId, String privateClientId, String username, UserStatus status) {

    public ChatUser withStatus(UserStatus status) {
        return this.status == status ? this : new ChatUser(clientId, privateClientId, username, status);
    }

}

package pl.training;

import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Stream;

@Repository
public class InMemoryChatUserRepository {

    private final Map<String, ChatUser> users = new HashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public void put(ChatUser user) {
        lock.writeLock().lock();
        users.put(user.principalName(), user);
        lock.writeLock().unlock();
    }

    public Optional<ChatUser> get(String id) {
        lock.readLock().lock();
        var result = Optional.ofNullable(users.get(id));
        lock.readLock().unlock();
        return result;
    }

    public Optional<ChatUser> remove(String id) {
        lock.writeLock().lock();
        var result = Optional.ofNullable(users.remove(id));
        lock.writeLock().unlock();
        return result;
    }

    public Collection<ChatUser> getConnectedUsers() {
        lock.readLock().lock();
        var connectedUsers = List.copyOf(users.values());
        lock.readLock().unlock();
        return connectedUsers;
    }

    public Collection<ChatUser> getVisibleUsers() {
        lock.readLock().lock();
        var visibleUsers = users.values().stream()
                .filter(user -> user.status().isVisible())
                .toList();
        lock.readLock().unlock();
        return visibleUsers;
    }

    public void updateStatus(String id, UserStatus status) {
        lock.writeLock().lock();
        get(id).ifPresent(user -> put(user.withStatus(status)));
        lock.writeLock().unlock();
    }

    public Stream<ChatUser> findByIds(Set<String> ids) {
        return getVisibleUsers().stream().filter(chatUser -> ids.contains(chatUser.principalName()));
    }

}

package pl.training;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toSet;

@Repository
public class RedisChatUserRepository {

    static final Duration TTL = Duration.ofSeconds(30);

    private static final String USERS_KEY = "chat:users";
    private static final String USER_KEY_PREFIX = "chat:user:";
    private static final String SESSIONS_KEY_SUFFIX = ":sessions";
    private static final String USERNAME_FIELD = "username";
    private static final String VISIBLE_FIELD = "visible";
    private static final String BUSY_FIELD = "busy";

    private final StringRedisTemplate redis;
    // sesje WebSocket podłączone do tej instancji: id sesji -> principalName
    private final Map<String, String> localSessions = new ConcurrentHashMap<>();
    // ostatni znany stan użytkowników, którzy mają sesję na tej instancji: principalName -> użytkownik
    private final Map<String, ChatUser> localUsers = new ConcurrentHashMap<>();

    public RedisChatUserRepository(StringRedisTemplate redis) {
        this.redis = redis;
    }

    /**
     * Rejestruje nową sesję WebSocket użytkownika (wywoływane przy CONNECT).
     *
     * Jeśli użytkownik ma już inną sesję, na tej albo innej instancji, jego hash jest już w Redisie i zostaje bez zmian,
     * żeby nowa karta nie nadpisała ustawionego wcześniej statusu domyślnym.
     *
     * @return true, jeśli to pierwsza żywa sesja użytkownika na wszystkich instancjach, czyli użytkownik właśnie dołączył
     */
    public boolean addSession(ChatUser user, String sessionId) {
        // najpierw sesja, potem kopia użytkownika: removeSession usuwa kopię, tylko gdy nie widzi żadnej lokalnej sesji
        localSessions.put(sessionId, user.principalName());
        var sessionsKey = sessionsKey(user.principalName());
        redis.opsForZSet().add(sessionsKey, sessionId, expiresAt());
        redis.expire(sessionsKey, TTL);
        var current = get(user.principalName()).orElse(user);
        localUsers.put(user.principalName(), current);
        store(current);
        return countLiveSessions(sessionsKey) == 1;
    }

    /**
     * Wyrejestrowuje sesję WebSocket (wywoływane przy DISCONNECT). Spring potrafi wysłać DISCONNECT dwa razy dla tej
     * samej sesji; drugie wywołanie nic nie zmienia i zwraca pusty wynik.
     *
     * Użytkownik znika z Redisa dopiero wtedy, gdy nie zostanie mu żadna żywa sesja na żadnej instancji.
     *
     * @return użytkownik, jeśli to była jego ostatnia sesja, czyli użytkownik właśnie wyszedł
     */
    public Optional<ChatUser> removeSession(String principalName, String sessionId) {
        localSessions.remove(sessionId);
        // kopia jest potrzebna, dopóki użytkownik ma jakąkolwiek sesję na tej instancji. computeIfPresent wykonuje się
        // atomowo względem localUsers.put z addSession, więc kopia nowej sesji tego samego użytkownika nie zostanie usunięta
        localUsers.computeIfPresent(principalName, (key, user) -> localSessions.containsValue(key) ? user : null);
        var sessionsKey = sessionsKey(principalName);
        redis.opsForZSet().remove(sessionsKey, sessionId);
        if (countLiveSessions(sessionsKey) > 0) {
            // użytkownik ma jeszcze inne karty, na tej albo innej instancji
            return Optional.empty();
        }
        var user = get(principalName);
        redis.delete(List.of(userKey(principalName), sessionsKey));
        redis.opsForZSet().remove(USERS_KEY, principalName);
        return user;
    }

    /**
     * Czyta dane użytkownika z Redisa.
     *
     * @return pusty wynik, jeśli użytkownika nie ma: wyszedł albo jego hash wygasł
     */
    public Optional<ChatUser> get(String principalName) {
        Map<String, String> fields = redis.<String, String>opsForHash().entries(userKey(principalName));
        if (fields.isEmpty()) {
            return Optional.empty();
        }
        var status = new UserStatus(Boolean.parseBoolean(fields.get(VISIBLE_FIELD)), Boolean.parseBoolean(fields.get(BUSY_FIELD)));
        return Optional.of(new ChatUser(principalName, fields.get(USERNAME_FIELD), status));
    }

    /**
     * @return id żywych sesji WebSocket użytkownika na wszystkich instancjach. Sesje, których nikt nie przedłużył
     * (np. z instancji, która padła), są pomijane, nawet jeśli jeszcze nie zostały usunięte ze zbioru.
     */
    public Set<String> getSessionIds(String principalName) {
        var sessionIds = redis.opsForZSet().rangeByScore(sessionsKey(principalName), now(), Double.POSITIVE_INFINITY);
        return sessionIds == null ? Set.of() : sessionIds;
    }

    /**
     * @return użytkownicy online, którzy nie są ukryci, posortowani po nazwie. Użytkownicy z chat:users, którym minął
     * czas wygaśnięcia, są pomijani, nawet jeśli removeExpiredUsers jeszcze ich nie usunął.
     */
    public List<ChatUser> getVisibleUsers() {
        var principalNames = redis.opsForZSet().rangeByScore(USERS_KEY, now(), Double.POSITIVE_INFINITY);
        if (principalNames == null) {
            return List.of();
        }
        return principalNames.stream()
                .map(this::get)
                .flatMap(Optional::stream)
                .filter(user -> user.status().isVisible())
                .sorted(Comparator.comparing(ChatUser::username))
                .toList();
    }

    /**
     * @return widoczni użytkownicy o podanych principalName. Nieznani i ukryci są pomijani, więc do ukrytego
     * użytkownika nie da się wysłać prywatnej wiadomości.
     */
    public Stream<ChatUser> findByIds(Set<String> principalNames) {
        return principalNames.stream()
                .map(this::get)
                .flatMap(Optional::stream)
                .filter(user -> user.status().isVisible());
    }

    /**
     * Zmienia status użytkownika. Zmiana przychodzi z sesji podłączonej do tej instancji, więc lokalna kopia
     * użytkownika istnieje. Służy za zapas, gdy hasha nie ma w Redisie, i jest aktualizowana, żeby ewentualne
     * odtworzenie hasha w refreshLocalSessions użyło już nowego statusu.
     */
    public void updateStatus(String principalName, UserStatus status) {
        get(principalName)
                .or(() -> Optional.ofNullable(localUsers.get(principalName)))
                .map(user -> user.withStatus(status))
                .ifPresent(user -> {
                    // replace, a nie put: jeśli ostatnia lokalna sesja właśnie się rozłączyła, kopia nie powstanie na nowo
                    localUsers.replace(principalName, user);
                    store(user);
                });
    }

    /**
     * @return id sesji WebSocket podłączonych do tej instancji
     */
    public Set<String> getLocalSessionIds() {
        return Set.copyOf(localSessions.keySet());
    }

    /**
     * Przedłuża wpisy użytkowników podłączonych do tej instancji, żeby nie wygasły (ChatUserKeepAlive wywołuje to
     * co 10 s). Dla każdego takiego użytkownika:
     *
     * 1. przedłuża jego sesje z tej instancji: score w zbiorze sesji i EXPIRE całego zbioru,
     * 2. przedłuża jego hash, a jeśli hasha nie ma, bo Redis stracił dane, odtwarza go z lokalnej kopii,
     * 3. przedłuża jego obecność na liście online: score w chat:users.
     *
     * W krokach 1 i 3 brakujące wpisy odtwarzają się same, bo ZADD tworzy element albo cały zbiór, jeśli go nie ma.
     * EXPIRE w kroku 2 niczego nie tworzy, dlatego hash wymaga osobnej obsługi.
     *
     * @return liczba użytkowników, których hash został odtworzony. Jeśli jest większa od zera, trzeba rozesłać klientom
     * listę użytkowników, bo w czasie, gdy danych brakowało, mogli dostać niepełną.
     */
    public int refreshLocalSessions() {
        var expiresAt = expiresAt();
        var restoredUsers = 0;
        for (var entry : localSessionIdsByUser().entrySet()) {
            var principalName = entry.getKey();
            // 1. sesje
            var sessionsKey = sessionsKey(principalName);
            entry.getValue().forEach(sessionId -> redis.opsForZSet().add(sessionsKey, sessionId, expiresAt));
            redis.expire(sessionsKey, TTL);
            // 2. hash; EXPIRE zwraca false, gdy klucza nie ma
            var hashExists = Boolean.TRUE.equals(redis.expire(userKey(principalName), TTL));
            if (!hashExists && restoreUser(principalName)) {
                restoredUsers++;
            }
            // 3. lista online
            redis.opsForZSet().add(USERS_KEY, principalName, expiresAt);
        }
        return restoredUsers;
    }

    /**
     * Usuwa z listy online użytkowników, których nikt nie przedłużył przez TTL, czyli takich, których wszystkie sesje
     * były na instancji, która padła. Ich hashe i zbiory sesji wygasną w Redisie same (EXPIRE).
     *
     * Wywołuje to każda instancja, ale ZREMRANGEBYSCORE jest atomowe, więc danego użytkownika usunie tylko jedna z nich.
     *
     * @return liczba usuniętych użytkowników. Jeśli jest większa od zera, trzeba rozesłać klientom nową listę, bo nie
     * przyszedł DISCONNECT, po którym zrobiłby to WebSockerDisconnectListener.
     */
    public long removeExpiredUsers() {
        var removed = redis.opsForZSet().removeRangeByScore(USERS_KEY, Double.NEGATIVE_INFINITY, now());
        return removed == null ? 0 : removed;
    }

    /**
     * Zapisuje hash użytkownika z lokalnej kopii. Kopii może przez chwilę nie być, gdy sesja jest właśnie dodawana
     * albo usuwana; wtedy addSession sam zapisze hash, a removeSession i tak go usuwa.
     *
     * @return true, jeśli hash został zapisany
     */
    private boolean restoreUser(String principalName) {
        var user = localUsers.get(principalName);
        if (user == null) {
            return false;
        }
        writeUserHash(user);
        return true;
    }

    /**
     * Zapisuje hash użytkownika i przedłuża jego obecność na liście online.
     */
    private void store(ChatUser user) {
        writeUserHash(user);
        redis.opsForZSet().add(USERS_KEY, user.principalName(), expiresAt());
    }

    private void writeUserHash(ChatUser user) {
        var userKey = userKey(user.principalName());
        redis.opsForHash().putAll(userKey, Map.of(
                USERNAME_FIELD, user.username(),
                VISIBLE_FIELD, String.valueOf(user.status().isVisible()),
                BUSY_FIELD, String.valueOf(user.status().isBusy())
        ));
        redis.expire(userKey, TTL);
    }

    /**
     * Najpierw usuwa ze zbioru sesje, których nikt nie przedłużył (np. z instancji, która padła), a potem liczy
     * pozostałe. Dzięki temu użytkownik, który po awarii instancji połączy się z inną, jest traktowany jak nowy, a nie
     * jak ktoś, kto ma jeszcze otwartą kartę.
     */
    private long countLiveSessions(String sessionsKey) {
        redis.opsForZSet().removeRangeByScore(sessionsKey, Double.NEGATIVE_INFINITY, now());
        var count = redis.opsForZSet().zCard(sessionsKey);
        return count == null ? 0 : count;
    }

    /**
     * @return sesje podłączone do tej instancji, pogrupowane według użytkownika: principalName -> id sesji
     */
    private Map<String, Set<String>> localSessionIdsByUser() {
        return localSessions.entrySet().stream()
                .collect(groupingBy(Map.Entry::getValue, mapping(Map.Entry::getKey, toSet())));
    }

    private static String userKey(String principalName) {
        return USER_KEY_PREFIX + principalName;
    }

    private static String sessionsKey(String principalName) {
        return USER_KEY_PREFIX + principalName + SESSIONS_KEY_SUFFIX;
    }

    // score w sorted setach to znacznik czasu w ms według zegara tej instancji (patrz OGRANICZENIA w opisie klasy)
    private static double now() {
        return System.currentTimeMillis();
    }

    private static double expiresAt() {
        return System.currentTimeMillis() + TTL.toMillis();
    }

}

package pl.training.async;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.Future;
import java.util.logging.Logger;

import static java.util.concurrent.CompletableFuture.completedFuture;

@Component
public class AsyncLogStatusTask {

    private static final Logger log = Logger.getLogger(AsyncLogStatusTask.class.getName());

    @Async
    public void task() {
        sleep(1_000);
        log.info("Current status: ok (%s, %s)".formatted(Instant.now(), Thread.currentThread().getName()));
    }

    @Async("importantTaskExecutor")
    public Future<String> taskWithResult() {
        sleep(1_000);
        log.info("Current status: ok (%s, %s)".formatted(Instant.now(), Thread.currentThread().getName()));
        return completedFuture("OK");
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }

}

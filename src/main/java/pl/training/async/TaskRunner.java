package pl.training.async;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

// @Component
public class TaskRunner implements ApplicationRunner {

    private static final Logger log = Logger.getLogger(TaskRunner.class.getName());

    private final AsyncLogStatusTask task;

    public TaskRunner(AsyncLogStatusTask task) {
        this.task = task;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Executing async task (%s)".formatted(Thread.currentThread().getName()));
        task.task();
        log.info("After task execution (%s)".formatted(Thread.currentThread().getName()));

        log.info("Executing async task (%s)".formatted(Thread.currentThread().getName()));
        var resultFuture = task.taskWithResult();
        log.info("Is finished: " + resultFuture.isDone());
        log.info("After task execution (%s)".formatted(Thread.currentThread().getName()));
        log.info("Result: " + resultFuture.get());
    }

}

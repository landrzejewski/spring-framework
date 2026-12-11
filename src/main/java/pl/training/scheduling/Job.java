package pl.training.scheduling;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.logging.Logger;

// @Component
public class Job implements ApplicationRunner {

    private static final Logger log = Logger.getLogger(Job.class.getName());

    private final TaskScheduler taskScheduler;

    public Job(@Qualifier("customTaskScheduler") TaskScheduler taskScheduler) {
        this.taskScheduler = taskScheduler;
    }

    // https://spring.io/blog/2020/11/10/new-in-spring-5-3-improved-cron-expressions
    // @Scheduled(cron = "@daily")
    // @Scheduled(cron = "0 * * * * *")
    // @Scheduled(fixedRate = 5_000)
    public void run() {
        log.info("Job started");
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // var scheduleFuture = taskScheduler.scheduleAtFixedRate(this::run, Duration.ofMillis(5_000));
        // var scheduleFuture = taskScheduler.schedule(this::run, new CronTrigger("0 * * * * *"));
        // scheduleFuture.cancel(false);
    }

}

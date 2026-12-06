package pl.training.cache;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@CacheConfig(cacheNames = "reports", keyGenerator = "simpleKeyGenerator")
@Service
public class ReportingService {

    private static final Logger log = Logger.getLogger(ReportingService.class.getName());

    @Cacheable
    public double generateMonthlySalesReport(int month, int year) {
        log.info("Generating monthly sales report");
        return (month + year) * 0.3;
    }

    @CacheEvict(allEntries = true)
    public void restart() {
        log.info("Resetting monthly sales cache");
    }

    @CacheEvict(key = "#reportId")
    public void resetReport(String reportId) {
        log.info("Resetting report with id " + reportId);
    }

    @CachePut(key = "#reportId")
    public Double insertReport(String reportId) {
        log.info("Inserting report with id " + reportId);
        return 0.0;
    }

}

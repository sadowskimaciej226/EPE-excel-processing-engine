package pl.sadowski.epeexcelprocessingengine.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Configuration
class ExecutorConfig {

    @Bean(destroyMethod = "shutdown")
    public ExecutorService excelExecutor (
            @Value("${app.processing.worker-count}") int workers,
            @Value("${app.processing.queue-capacity}") int queueCapacity) {
        return new ThreadPoolExecutor(
                workers,
                workers,
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                Thread.ofPlatform()
                        .name("excel-worker-", 0)
                        .factory(),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}

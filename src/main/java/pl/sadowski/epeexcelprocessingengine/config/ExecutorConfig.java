package pl.sadowski.epeexcelprocessingengine.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;

@Configuration
class ExecutorConfig {

    @Bean(destroyMethod = "shutdown")
    public ExecutorService producerExecutor(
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

    @Bean(destroyMethod = "shutdown")
    public ExecutorService consumerExecutor (
            @Value("${app.processing.consumer-count:2}") int consumerCount) {
        return Executors.newFixedThreadPool(consumerCount,
                Thread.ofPlatform().name("excel-consumer", 0).factory());
    }
}

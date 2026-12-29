package pl.sadowski.epeexcelprocessingengine.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.sadowski.epeexcelprocessingengine.processing.batch.BatchMessage;
import pl.sadowski.epeexcelprocessingengine.processing.batch.ExcelRecordBatch;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Configuration
class BatchQueueConfig {

    @Bean
    public BlockingQueue<BatchMessage> excelBatchQueue(
            @Value("${app.processing.queue-capacity}") int queueCapacity) {
        return new ArrayBlockingQueue<>(queueCapacity);

    }
}

package pl.sadowski.epeexcelprocessingengine.processing.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pl.sadowski.epeexcelprocessingengine.domain.ExcelRecord;
import pl.sadowski.epeexcelprocessingengine.processing.ExcelParser;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

@Component
public class ExcelBatchProducer {

    private static final Logger log = LoggerFactory.getLogger(ExcelBatchProducer.class);

    private final ExcelParser excelParser;
    private final BlockingQueue<BatchMessage> excelBatchQueue;
    private final int batchSize;
    private final PipelineState pipelineState;


    ExcelBatchProducer(ExcelParser excelParser,
                       BlockingQueue<BatchMessage> excelBatchQueue,
                       @Value( "${app.processing.batch.size:1000}" ) int batchSize, PipelineState pipelineState) {
        this.excelParser = excelParser;
        this.excelBatchQueue = excelBatchQueue;
        this.batchSize = batchSize;
        this.pipelineState = pipelineState;
    }

    public void produce(Path file, Long jobId) throws InterruptedException {

        log.info("Starting batch production for file: {}", file);

        List<ExcelRecord> records = excelParser.parse(file);

        for (int i = 0; i < records.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, records.size());

            List<ExcelRecord> batch = records.subList(i, endIndex);

            ExcelRecordBatch excelRecordBatch = new ExcelRecordBatch(jobId, batch);

            while (!pipelineState.isFailed()) {
                boolean added = excelBatchQueue.offer(
                        excelRecordBatch,
                        500,
                        TimeUnit.MILLISECONDS
                );

                if (added) {
                    break;
                }
            }

            if (!pipelineState.isFailed()) {
                throw new IllegalStateException("Pipeline failed");
            }

            log.debug("Produced batch of {} records for job {}", batch.size(), jobId);
        }

        log.info("Finished batch production for job {}", jobId);
    }
}

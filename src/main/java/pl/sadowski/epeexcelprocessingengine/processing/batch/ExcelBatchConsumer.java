package pl.sadowski.epeexcelprocessingengine.processing.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.sadowski.epeexcelprocessingengine.persistance.BatchWriter;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

@Component
public class ExcelBatchConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ExcelBatchConsumer.class);

    private final BlockingQueue<BatchMessage> excelBatchQueue;
    private final BatchWriter batchWriter;
    private final PipelineState pipelineState;

    ExcelBatchConsumer(BlockingQueue<BatchMessage> excelBatchQueue, BatchWriter batchWriter, PipelineState pipelineState) {
        this.excelBatchQueue = excelBatchQueue;
        this.batchWriter = batchWriter;
        this.pipelineState = pipelineState;
    }

    public void consume() throws InterruptedException {
        logger.info("Consuming started at thread {}", Thread.currentThread().getName());

        try {
            while (!pipelineState.isFailed()) {
                BatchMessage batchMessage = excelBatchQueue.poll(500, TimeUnit.MILLISECONDS);

                if (batchMessage == null) {
                    continue;
                }

                if (batchMessage == PoisonPill.INSTANCE) {
                    logger.info("Received POISON PILL. Shutting down thread {}", Thread.currentThread().getName());
                    return;
                }

                ExcelRecordBatch excelRecordBatch = (ExcelRecordBatch) batchMessage;

                batchWriter.write(excelRecordBatch.records());

                logger.debug("Consumed for job {}", excelRecordBatch.jobId());
            }
        } catch (RuntimeException e) {
            pipelineState.markAsFailed();
            logger.error("Consuming failed at thread {}", Thread.currentThread().getName(), e);
            throw e;
        }
    }
}

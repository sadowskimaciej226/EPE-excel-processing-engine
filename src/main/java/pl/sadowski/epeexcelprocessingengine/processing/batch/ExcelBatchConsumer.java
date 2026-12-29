package pl.sadowski.epeexcelprocessingengine.processing.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.sadowski.epeexcelprocessingengine.persistance.BatchWriter;

import java.util.concurrent.BlockingQueue;

@Component
public class ExcelBatchConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ExcelBatchConsumer.class);

    private final BlockingQueue<BatchMessage> excelBatchQueue;
    private final BatchWriter batchWriter;

    ExcelBatchConsumer(BlockingQueue<BatchMessage> excelBatchQueue, BatchWriter batchWriter) {
        this.excelBatchQueue = excelBatchQueue;
        this.batchWriter = batchWriter;
    }

    public void consume() throws InterruptedException {
        logger.info("Consuming started at thread {}", Thread.currentThread().getName());

        while (true) {
            BatchMessage batchMessage = excelBatchQueue.take();

            if (batchMessage == PoisonPill.INSTANCE) {
                logger.info("Received POISON PILL. Shutting down thread {}", Thread.currentThread().getName());
                return;
            }

            ExcelRecordBatch excelRecordBatch = (ExcelRecordBatch) batchMessage;

            batchWriter.write(excelRecordBatch.records());

            logger.debug("Consumed for job {}", excelRecordBatch.jobId());
        }
    }
}

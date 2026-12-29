package pl.sadowski.epeexcelprocessingengine.processing;

import org.springframework.stereotype.Component;
import pl.sadowski.epeexcelprocessingengine.processing.batch.ExcelBatchProducer;

import java.nio.file.Path;

@Component
public class ExcelProcessingWorker {

    private final ExcelBatchProducer excelBatchProducer;

    public ExcelProcessingWorker(ExcelBatchProducer excelBatchProducer) {
        this.excelBatchProducer = excelBatchProducer;
    }

    public void process(Path file, Long jobId) throws InterruptedException{
        excelBatchProducer.produce(file, jobId);
    }
}

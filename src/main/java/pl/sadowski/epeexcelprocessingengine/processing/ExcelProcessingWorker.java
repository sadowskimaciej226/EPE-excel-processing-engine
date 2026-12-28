package pl.sadowski.epeexcelprocessingengine.processing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.sadowski.epeexcelprocessingengine.domain.ExcelRecord;
import pl.sadowski.epeexcelprocessingengine.persistance.BatchWriter;

import java.nio.file.Path;
import java.util.List;

@Component
public class ExcelProcessingWorker {

    private static final Logger log = LoggerFactory.getLogger(ExcelProcessingWorker.class);
    private final ExcelParser excelParser;
    private final BatchWriter batchWriter;

    private static final int BATCH_SIZE = 1_000;

    public ExcelProcessingWorker(ExcelParser excelParser, BatchWriter batchWriter) {
        this.excelParser = excelParser;
        this.batchWriter = batchWriter;
    }

    public void process(Path file) {

        String threadName = Thread.currentThread().getName();

        log.info("Processing file {} on thread {}", file.getFileName(),  threadName);
        try {
            validateFile(file);
            List<ExcelRecord> excelFiles = excelParser.parse(file);
            log.info("Parsed {} excel files from file {}", excelFiles.size(), file.getFileName());

            for (int i = 0; i < excelFiles.size(); i += BATCH_SIZE) {
                int endIndex = Math.min(excelFiles.size(), i + BATCH_SIZE);
                List<ExcelRecord> batch = excelFiles.subList(i, endIndex);
                batchWriter.write(batch);
            }
        }  catch (Exception e) {
            log.error("Error processing file {}: {}", file.getFileName(), e.getMessage());
            throw new ExcelProcessingException("Failed to process file: " + file.getFileName(), e);
        }
    }

    private void validateFile(Path file) {
        if (!file.getFileName().toString().endsWith(".xlsx")) {
            throw new IllegalArgumentException("Excel files must end with .xlsx");
        }
    }
}

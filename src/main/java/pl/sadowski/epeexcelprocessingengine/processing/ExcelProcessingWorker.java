package pl.sadowski.epeexcelprocessingengine.processing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
public class ExcelProcessingWorker {

    private static final Logger log = LoggerFactory.getLogger(ExcelProcessingWorker.class);

    public void process(Path file) {

        String threadName = Thread.currentThread().getName();

        log.info("Processing file {} on thread {}", file.getFileName(),  threadName);

        //TODO
        /*
        1. Validate file
        2. Parse Excel
        3. Create batches
        4. Persist batches
        5. Update processing status
         */
    }
}

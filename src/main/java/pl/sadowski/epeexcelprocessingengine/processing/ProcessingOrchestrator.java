package pl.sadowski.epeexcelprocessingengine.processing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import pl.sadowski.epeexcelprocessingengine.discovery.FileDiscoveryService;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ProcessingOrchestrator {

    private static final Logger log= LoggerFactory.getLogger(ProcessingOrchestrator.class);

    private final FileDiscoveryService fileDiscoveryService;
    private final ExcelProcessingWorker worker;
    private final ExecutorService executor;

    private final AtomicBoolean running = new AtomicBoolean(false);


    public ProcessingOrchestrator(FileDiscoveryService fileDiscoveryService,
                                  ExcelProcessingWorker excelProcessingWorker,
                                  @Qualifier("excelExecutor") ExecutorService executor) {
        this.fileDiscoveryService = fileDiscoveryService;
        this.worker = excelProcessingWorker;
        this.executor = executor;
    }

    public void processPendingFiles() {
        if (!running.compareAndSet(false, true)) {
            log.warn("Processing is already running");
            return;
        }

        try {
            List<Path> excelFiles = fileDiscoveryService.findExcelFiles();

            log.info("Found {} excel files", excelFiles.size());

            List<CompletableFuture<Void>> tasks = excelFiles.stream()
                    .map(file -> CompletableFuture.runAsync(
                            () -> worker.process(file),
                            executor
                    ).whenComplete((result, throwable) -> {
                        if (throwable != null) {
                            log.error("Error while processing file: {}", file, throwable);
                        }

                    }))
                    .toList();

            CompletableFuture.allOf(
                    tasks.toArray(CompletableFuture[]::new)
            ).join();
        } finally {
            running.set(false);
        }
    }
}

package pl.sadowski.epeexcelprocessingengine.processing;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.sadowski.epeexcelprocessingengine.discovery.FileDiscoveryService;
import pl.sadowski.epeexcelprocessingengine.domain.ProcessingJob;
import pl.sadowski.epeexcelprocessingengine.domain.ProcessingStatus;
import pl.sadowski.epeexcelprocessingengine.persistance.JdbcProcessingJobRepository;
import pl.sadowski.epeexcelprocessingengine.processing.batch.BatchMessage;
import pl.sadowski.epeexcelprocessingengine.processing.batch.ExcelBatchConsumer;
import pl.sadowski.epeexcelprocessingengine.processing.batch.PipelineState;
import pl.sadowski.epeexcelprocessingengine.processing.batch.PoisonPill;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.IntStream;

@Service
public class ProcessingOrchestrator {

    private static final Logger log= LoggerFactory.getLogger(ProcessingOrchestrator.class);

    private final FileDiscoveryService fileDiscoveryService;
    private final ExcelProcessingWorker worker;
    private final ExcelBatchConsumer batchConsumer;

    private final FileHashService fileHashService;
    private final JdbcProcessingJobRepository processingJobRepository;

    private final ExecutorService producerExecutor;
    private final ExecutorService consumerExecutor;

    private final BlockingQueue<BatchMessage> batchQueue;
    private final PipelineState pipelineState;
    private final int consumerCount;

    private final AtomicBoolean running = new AtomicBoolean(false);

    public ProcessingOrchestrator(FileDiscoveryService fileDiscoveryService,
                                  ExcelProcessingWorker worker,
                                  ExcelBatchConsumer batchConsumer, FileHashService fileHashService, JdbcProcessingJobRepository processingJobRepository,
                                  @Qualifier("producerExecutor") ExecutorService producerExecutor,
                                  @Qualifier("consumerExecutor") ExecutorService consumerExecutor,
                                  BlockingQueue<BatchMessage> batchQueue, PipelineState pipelineState,
                                  @Value("${app.processing.consumer-count}") int consumerCount) {
        this.fileDiscoveryService = fileDiscoveryService;
        this.worker = worker;
        this.batchConsumer = batchConsumer;
        this.fileHashService = fileHashService;
        this.processingJobRepository = processingJobRepository;
        this.producerExecutor = producerExecutor;
        this.consumerExecutor = consumerExecutor;
        this.batchQueue = batchQueue;
        this.pipelineState = pipelineState;
        this.consumerCount = consumerCount;
    }


    public void processPendingFiles() {
        if (!running.compareAndSet(false, true)) {
            log.warn("Processing is already running");
            return;
        }
        batchQueue.clear();
        pipelineState.reset();

        try {
            List<Path> foundExcelFiles = fileDiscoveryService.findExcelFiles();

            log.info("Found {} Excel files", foundExcelFiles.size());

            if (foundExcelFiles.isEmpty()) {
                return;
            }

            List<CompletableFuture<Void>> consumerTasks = startConsumerTasks();
            List<CompletableFuture<Void>> producerTasks = startProducerTasks(foundExcelFiles);
            CompletionException producerFailure = null;
            try {
                CompletableFuture.allOf(producerTasks.toArray(CompletableFuture[]::new))
                        .join();
            } catch (CompletionException e) {
                producerFailure = e;
            } finally {
                stopConsuming();
            }
            CompletableFuture.allOf(consumerTasks.toArray(CompletableFuture[]::new))
                    .join();

            if (producerFailure != null) {
                throw producerFailure;
            }
            log.info("Finished processing");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted", e);
        } finally {
            running.set(false);
        }
    }

    private Optional<ProcessingJob> prepareJob(Path file) {
        String hash = fileHashService.calculateSha256(file);

        Optional<ProcessingJob> created = processingJobRepository.createIfAbsent(file, hash);

        ProcessingJob processingJob = created.orElseGet(() ->
                processingJobRepository.findByHash(hash).orElseThrow());

        if (processingJob.status() == ProcessingStatus.PROCESSING
                || processingJob.status() == ProcessingStatus.COMPLETED) {
            log.info("Skipping processing file {} with status {}", file, processingJob.status());
            return Optional.empty();
        }

        if (!processingJobRepository.tryStart(processingJob.id())) {
            log.info("Could not acquire processing job for file {}", file);
            return Optional.empty();
        }
        return Optional.of(processingJob);


    }

    private void stopConsuming() throws InterruptedException {
        for (int i = 0; i < consumerCount; i++) {
            while (!pipelineState.isFailed()) {
                boolean added = batchQueue.offer(
                        PoisonPill.INSTANCE,
                        500,
                        TimeUnit.MILLISECONDS
                );

                if (added) {
                    break;
                }
                if (pipelineState.isFailed()) {
                    break;
                }
            }
        }
    }

    private @NonNull List<CompletableFuture<Void>> startProducerTasks(List<Path> foundExcelFiles) {
        return foundExcelFiles.stream()
                .map(file -> CompletableFuture.runAsync(() -> {
                    try {
                        worker.process(file, null);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new CompletionException(e);
                    }
                }, producerExecutor))
                .toList();
    }

    private @NonNull List<CompletableFuture<Void>> startConsumerTasks() {
        return IntStream.range(0, consumerCount)
                .mapToObj(i -> CompletableFuture.runAsync(() -> {
                    try {
                        batchConsumer.consume();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new CompletionException(e);
                    }
                }, consumerExecutor))
                .toList();
    }
}

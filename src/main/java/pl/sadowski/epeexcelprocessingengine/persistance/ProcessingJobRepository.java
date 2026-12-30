package pl.sadowski.epeexcelprocessingengine.persistance;

import pl.sadowski.epeexcelprocessingengine.domain.ProcessingJob;

import java.nio.file.Path;
import java.util.Optional;

interface ProcessingJobRepository {

    Optional<ProcessingJob> findByHash(String fileHash);

    Optional<ProcessingJob> createIfAbsent(Path file, String fileHash);

    boolean tryStart(Long jobId);

    void markAsCompleted(Long jobId, long recordsProcessed);

    void markAsFailed(Long jobId, String errorMessage);
}

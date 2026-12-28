package pl.sadowski.epeexcelprocessingengine.persistance;

import pl.sadowski.epeexcelprocessingengine.domain.ProcessingJob;

import java.nio.file.Path;

public interface ProcessingJobRepository {

    ProcessingJob create(Path file, String fileHash);

    boolean isAlreadyCompleted(String fileHash);

    void markAsProcessing(Long jobId);

    void markAsCompleted(Long jobId, long recordsProcessed);

    void markAsFailed(Long jobId, String errorMessage);
}

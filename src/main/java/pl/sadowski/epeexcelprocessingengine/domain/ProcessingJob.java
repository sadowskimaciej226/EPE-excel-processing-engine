package pl.sadowski.epeexcelprocessingengine.domain;

import java.time.OffsetDateTime;

public record ProcessingJob(
        Long id,
        String filePath,
        String fileName,
        String fileHash,
        ProcessingStatus status,
        long recordsProcessed,
        String errorMessage,
        OffsetDateTime createdAt,
        OffsetDateTime startedAt,
        OffsetDateTime finishedAt
) {
}

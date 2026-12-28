package pl.sadowski.epeexcelprocessingengine.persistance;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pl.sadowski.epeexcelprocessingengine.domain.ProcessingJob;
import pl.sadowski.epeexcelprocessingengine.domain.ProcessingStatus;
import java.nio.file.Path;
import java.time.OffsetDateTime;

@Repository
public class JdbcProcessingJobRepository implements ProcessingJobRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcProcessingJobRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<ProcessingJob> ROW_MAPPER = (rs, rowNum) ->
            new ProcessingJob(
                    rs.getLong("id"),
                    rs.getString("file_path"),
                    rs.getString("file_name"),
                    rs.getString("file_hash"),
                    ProcessingStatus.valueOf(rs.getString("status")),
                    rs.getLong("records_processed"),
                    rs.getString("error_message"),
                    rs.getObject("created_at", OffsetDateTime.class),
                    rs.getObject("started_at", OffsetDateTime.class),
                    rs.getObject("finished_at", OffsetDateTime.class)
            );

    @Override
    public ProcessingJob create(Path file, String fileHash) {
        Path normalizedPath = file.toAbsolutePath().normalize();

        String sql = """
                INSERT INTO processing_job (
                    file_path,
                    file_name,
                    file_hash,
                    status
                )
                VALUES (?, ?, ?, ?)
                RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                ROW_MAPPER,
                normalizedPath.toString(),
                normalizedPath.getFileName().toString(),
                fileHash,
                ProcessingStatus.PENDING.name()
        );
    }

    @Override
    public boolean isAlreadyCompleted(String fileHash) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM processing_job
                    WHERE file_hash = ?
                      AND status = 'COMPLETED'
                )
                """;

        Boolean result = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                fileHash
        );

        return Boolean.TRUE.equals(result);
    }

    @Override
    public void markAsProcessing(Long jobId) {
        String sql = """
                UPDATE processing_job
                SET status = 'PROCESSING',
                    started_at = CURRENT_TIMESTAMP
                WHERE id = ?
                  AND status = 'PENDING'
                """;

        updateStatus(sql, jobId);
    }

    @Override
    public void markAsCompleted(Long jobId, long recordsProcessed) {
        String sql = """
                UPDATE processing_job
                SET status = 'COMPLETED',
                    records_processed = ?,
                    finished_at = CURRENT_TIMESTAMP,
                    error_message = NULL
                WHERE id = ?
                  AND status = 'PROCESSING'
                """;

        int updated = jdbcTemplate.update(sql, recordsProcessed, jobId);
        verifyUpdate(updated, jobId);
    }

    @Override
    public void markAsFailed(Long jobId, String errorMessage) {
        String sql = """
                UPDATE processing_job
                SET status = 'FAILED',
                    error_message = ?,
                    finished_at = CURRENT_TIMESTAMP
                WHERE id = ?
                  AND status = 'PROCESSING'
                """;

        int updated = jdbcTemplate.update(sql, errorMessage, jobId);
        verifyUpdate(updated, jobId);
    }

    private void updateStatus(String sql, Long jobId) {
        int updated = jdbcTemplate.update(sql, jobId);
        verifyUpdate(updated, jobId);
    }

    private void verifyUpdate(int updated, Long jobId) {
        if (updated != 1) {
            throw new IllegalStateException(
                    "Cannot update processing job with id: " + jobId
            );
        }
    }
}

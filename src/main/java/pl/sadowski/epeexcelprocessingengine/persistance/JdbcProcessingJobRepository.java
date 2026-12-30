package pl.sadowski.epeexcelprocessingengine.persistance;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pl.sadowski.epeexcelprocessingengine.domain.ProcessingJob;
import pl.sadowski.epeexcelprocessingengine.domain.ProcessingStatus;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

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
    public Optional<ProcessingJob> createIfAbsent(Path file, String fileHash) {
        Path normalizedPath = file.toAbsolutePath().normalize();

        String sql = """
                INSERT INTO processing_job (
                    file_path,
                    file_name,
                    file_hash,
                    status
                )
                VALUES (?, ?, ?, ?)
                ON CONFLICT (file_hash) DO NOTHING
                RETURNING *
                """;

        List<ProcessingJob> jobs = jdbcTemplate.query(
                sql,
                ROW_MAPPER,
                normalizedPath.toString(),
                normalizedPath.getFileName().toString(),
                fileHash,
                ProcessingStatus.PENDING.name()
        );

        return jobs.stream().findFirst();
    }

    @Override
    public boolean tryStart(Long jobId) {
        String sql = """
            UPDATE processing_job
            SET status = 'PROCESSING',
                started_at = CURRENT_TIMESTAMP,
                finished_at = NULL,
                records_processed = 0,
                error_message = NULL
            WHERE id = ?
              AND status IN ('PENDING', 'FAILED')
            """;

        return jdbcTemplate.update(sql, jobId) == 1;
    }

    @Override
    public Optional<ProcessingJob> findByHash(String fileHash) {
        String sql = """
            SELECT *
            FROM processing_job
            WHERE file_hash = ?
            """;

        List<ProcessingJob> jobs = jdbcTemplate.query(
                sql,
                ROW_MAPPER,
                fileHash
        );

        return jobs.stream().findFirst();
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

    private void verifyUpdate(int updated, Long jobId) {
        if (updated != 1) {
            throw new IllegalStateException(
                    "Cannot update processing job with id: " + jobId
            );
        }
    }
}

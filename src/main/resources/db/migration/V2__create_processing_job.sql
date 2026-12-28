CREATE TABLE processing_job (
    id BIGSERIAL PRIMARY KEY,

    file_path TEXT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_hash CHAR(64) NOT NULL,

    status VARCHAR(20) NOT NULL,

    records_processed BIGINT NOT NULL DEFAULT 0,

    error_messages TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMPTZ,
    finished_at TIMESTAMPTZ,

    CONSTRAINT chk_processing_job_status
                            CHECK ( status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED') )
);

CREATE INDEX idx_processing_job_status
    ON processing_job(status)
    WHERE status = 'PENDING';

CREATE INDEX idx_processing_job_file_path
    ON processing_job(file_path);
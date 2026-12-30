CREATE TABLE processing_job (
    id BIGSERIAL PRIMARY KEY,

    file_path TEXT NOT NULL,
    file_name VARCHAR(64) NOT NULL,
    file_hash VARCHAR(64) NOT NULL UNIQUE,

    status VARCHAR(20) NOT NULL,

    records_processed BIGINT NOT NULL DEFAULT 0,
    error_message TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMPTZ,
    finished_at TIMESTAMPTZ,

    CONSTRAINT chk_processing_job_status
                            CHECK (status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED')),

    CONSTRAINT chk_processing_job_records
                            CHECK (records_processed >=0),

    CONSTRAINT chk_processing_job_hash
                            CHECK (file_hash ~ '^[0-9a-f]{64}$')
);

CREATE INDEX idx_processing_job_status
    ON processing_job(status)
    WHERE status IN ('PENDING', 'PROCESSING');
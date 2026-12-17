CREATE TABLE tickets(
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(20) DEFAULT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    idempotency_key UUID NOT NULL,
    request_hash TEXT NOT NULL,

    CONSTRAINT fk_ticket_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_ticket_user_idempotency_key UNIQUE (user_id, idempotency_key),
    CONSTRAINT chk_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_status CHECK (status IN ('RECEIVED', 'PENDING', 'PROCESSING', 'CLASSIFIED', 'FAILED', 'REVIEW_REQUIRED'))
);

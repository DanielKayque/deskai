CREATE TABLE outbox_events(
    id UUID PRIMARY KEY,
    aggregate_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    published_at TIMESTAMPTZ DEFAULT NULL,
    attempts INT NOT NULL DEFAULT 0,

    CONSTRAINT chk_attempts CHECK (attempts >= 0)
);

CREATE INDEX idx_outbox_unpublished ON outbox_events(published_at) WHERE published_at IS NULL;

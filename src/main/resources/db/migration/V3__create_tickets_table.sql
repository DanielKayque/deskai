CREATE TABLE tickets(
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(20) DEFAULT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',

    CONSTRAINT fk_ticket_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT chk_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_status CHECK (status IN ('RECEIVED', 'PENDING', 'PROCESSING', 'CLASSIFIED', 'FAILED', 'REVIEW_REQUIRED'))
);
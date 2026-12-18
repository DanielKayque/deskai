CREATE TABLE evaluated_tickets(
    id UUID PRIMARY KEY,
    ticket_id UUID NOT NULL,
    evaluated_at TIMESTAMPTZ NOT NULL,
    ai_priority VARCHAR(20) DEFAULT NULL,
    ai_justification TEXT DEFAULT NULL,
    ai_model VARCHAR(50) NOT NULL,
    final_priority VARCHAR(20) DEFAULT NULL,
    final_justification TEXT DEFAULT NULL,
    reviewed_by UUID DEFAULT NULL,
    reviewed_at TIMESTAMPTZ DEFAULT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PROCESSING',

    CONSTRAINT fk_ticket_evaluated_tickets FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviewed_by_evaluated_tickets FOREIGN KEY (reviewed_by) REFERENCES users(id),
    CONSTRAINT chk_status_evaluated_tickets CHECK (status IN ('PROCESSING', 'CLASSIFIED', 'FAILED', 'REVIEWED', 'REVIEW_REQUIRED')),
    CONSTRAINT chk_ai_priority_evaluated_tickets CHECK (ai_priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_final_priority_evaluated_tickets CHECK (final_priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'))
);

CREATE UNIQUE INDEX idx_ticket_evaluated_tickets ON evaluated_tickets(ticket_id);
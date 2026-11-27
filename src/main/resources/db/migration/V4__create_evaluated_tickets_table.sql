CREATE TABLE evaluated_tickets(
    id UUID PRIMARY KEY,
    ticket_id UUID NOT NULL,
    evaluated_at TIMESTAMP NOT NULL,
    priority VARCHAR(20) NOT NULL,
    justification TEXT,

    CONSTRAINT fk_ticket_evaluated_tickets FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE
);
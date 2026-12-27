package com.ai.deskai.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class EvaluatedTicket {

    private UUID id;
    private UUID ticketId;
    private Instant evaluatedAt;
    private String priority;
    private String justification;

    public EvaluatedTicket(UUID id, UUID ticketId, Instant evaluatedAt, String priority, String justification) {
        this.id = id;
        this.ticketId = ticketId;
        this.evaluatedAt = evaluatedAt;
        this.priority = priority;
        this.justification = justification;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EvaluatedTicket that = (EvaluatedTicket) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public UUID getId() {
        return id;
    }

    public UUID getTicketId() {
        return ticketId;
    }

    public Instant getEvaluatedAt() {
        return evaluatedAt;
    }

    public String getPriority() {
        return priority;
    }

    public String getJustification() {
        return justification;
    }
}

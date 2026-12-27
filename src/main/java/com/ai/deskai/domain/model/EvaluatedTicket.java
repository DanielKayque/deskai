package com.ai.deskai.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class EvaluatedTicket {

    private UUID id;
    private UUID ticketId;
    private Instant evaluatedAt;
    private TicketPriority aiPriority;
    private String aiJustification;
    private String aiModel;
    private TicketPriority finalPriority;
    private String finalJustification;
    private UUID reviewedBy;
    private Instant reviewedAt;
    private EvaluationStatus status;

    public EvaluatedTicket(UUID id, UUID ticketId, Instant evaluatedAt, String aiModel) {
        this(id, ticketId, evaluatedAt, null, null, aiModel, null, null, null, null, EvaluationStatus.PROCESSING);
    }

    public EvaluatedTicket(UUID id, UUID ticketId, Instant evaluatedAt, TicketPriority aiPriority, String aiJustification,
                           String aiModel, TicketPriority finalPriority, String finalJustification,
                           UUID reviewedBy, Instant reviewedAt, EvaluationStatus status) {
        this.id = id;
        this.ticketId = ticketId;
        this.evaluatedAt = evaluatedAt;
        this.aiPriority = aiPriority;
        this.aiJustification = aiJustification;
        this.aiModel = aiModel;
        this.finalPriority = finalPriority;
        this.finalJustification = finalJustification;
        this.reviewedBy = reviewedBy;
        this.reviewedAt = reviewedAt;
        this.status = status;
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

    public UUID getId() { return id; }
    public UUID getTicketId() { return ticketId; }
    public Instant getEvaluatedAt() { return evaluatedAt; }
    public TicketPriority getAiPriority() { return aiPriority; }
    public String getAiJustification() { return aiJustification; }
    public String getAiModel() { return aiModel; }
    public TicketPriority getFinalPriority() { return finalPriority; }
    public String getFinalJustification() { return finalJustification; }
    public UUID getReviewedBy() { return reviewedBy; }
    public Instant getReviewedAt() { return reviewedAt; }
    public EvaluationStatus getStatus() { return status; }
}

package com.ai.deskai.adapters.out.persistence.entity;

import com.ai.deskai.domain.model.EvaluationStatus;
import com.ai.deskai.domain.model.TicketPriority;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "evaluated_tickets")
@Getter
public class EvaluatedTicketsEntity {

    @Id
    private UUID id;

    @Column(name = "ticket_id", nullable = false, unique = true)
    private UUID ticketId;

    @Column(name = "evaluated_at", nullable = false)
    private Instant evaluatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_priority")
    private TicketPriority aiPriority;

    @Column(name = "ai_justification", columnDefinition = "TEXT")
    private String aiJustification;

    @Column(name = "ai_model", nullable = false, length = 50)
    private String aiModel;

    @Enumerated(EnumType.STRING)
    @Column(name = "final_priority")
    private TicketPriority finalPriority;

    @Column(name = "final_justification", columnDefinition = "TEXT")
    private String finalJustification;

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private EvaluationStatus status;
}

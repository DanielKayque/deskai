package com.ai.deskai.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Ticket {
    private UUID id;
    private UUID userId;
    private String title;
    private Instant createdAt;
    private String description;
    private TicketPriority priority;
    private TicketStatus status;
    private UUID idempotencyKey;
    private String requestHash;

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getDescription() {
        return description;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public UUID getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public Ticket(UUID id, UUID userId, String title, Instant createdAt, String description, String requestHash, UUID idempotencyKey) {
        this(id, userId, title, createdAt, description, null, TicketStatus.RECEIVED, requestHash, idempotencyKey);
    }

    public Ticket(UUID id, UUID userId, String title, Instant createdAt, String description, TicketPriority priority, TicketStatus status, String requestHash, UUID idempotencyKey) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.createdAt = createdAt;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.requestHash = requestHash;
        this.idempotencyKey = idempotencyKey;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ticket ticket = (Ticket) o;
        return Objects.equals(id, ticket.id) && Objects.equals(userId, ticket.userId) && Objects.equals(title, ticket.title) && Objects.equals(createdAt, ticket.createdAt) && Objects.equals(description, ticket.description) && priority == ticket.priority && status == ticket.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, title, createdAt, description, priority, status);
    }
}

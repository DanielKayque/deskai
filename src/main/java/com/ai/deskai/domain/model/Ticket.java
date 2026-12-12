package com.ai.deskai.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Ticket {
    private UUID id;
    private UUID customerId;
    private Instant createdAt;
    private String description;
    private TicketPriority priority;
    private TicketStatus status;
    private UUID idempotencyKey;
    private String requestHash;

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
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

    public Ticket(UUID id, UUID customerId, Instant createdAt, String description, TicketPriority priority, String requestHash, UUID idempotencyKey) {
        this(id, customerId, createdAt, description, priority, TicketStatus.RECEIVED, requestHash, idempotencyKey);
    }

    public Ticket(UUID id, UUID customerId, Instant createdAt, String description, TicketPriority priority, TicketStatus status, String requestHash, UUID idempotencyKey) {
        this.id = id;
        this.customerId = customerId;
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
        return Objects.equals(id, ticket.id) && Objects.equals(customerId, ticket.customerId) && Objects.equals(createdAt, ticket.createdAt) && Objects.equals(description, ticket.description) && priority == ticket.priority && status == ticket.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customerId, createdAt, description, priority, status);
    }
}

package com.ai.deskai.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class OutboxEvent {
    private UUID id;
    private UUID aggregateId;
    private Map<String, Object> payload;
    private Instant createdAt;
    private Instant publishedAt;
    private int attempts;
    private TicketEvent eventType;

    public void markAsPublished(){
        this.publishedAt = Instant.now();
    }
    public void incrementAttempts(){
        this.attempts++;
    }

    public OutboxEvent(UUID id, UUID aggregateId, Map<String, Object> payload, Instant createdAt, Instant publishedAt, int attempts, TicketEvent eventType) {
        this.id = id;
        this.aggregateId = aggregateId;
        this.payload = payload;
        this.createdAt = createdAt;
        this.publishedAt = publishedAt;
        this.attempts = attempts;
        this.eventType = eventType;
    }

    public UUID getId() {
        return id;
    }

    public UUID getAggregateId() {
        return aggregateId;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public TicketEvent getEventType() {
        return eventType;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OutboxEvent that = (OutboxEvent) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

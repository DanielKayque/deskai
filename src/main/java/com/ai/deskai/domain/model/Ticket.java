package com.ai.deskai.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Ticket {
    private UUID id;
    private Customer customer;
    private Instant createdAt;
    private String description;
    private TicketPriority priority;
    private TicketStatus status;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ticket ticket = (Ticket) o;
        return Objects.equals(id, ticket.id) && Objects.equals(customer, ticket.customer) && Objects.equals(createdAt, ticket.createdAt) && Objects.equals(description, ticket.description) && priority == ticket.priority && status == ticket.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customer, createdAt, description, priority, status);
    }

    public UUID getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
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

    public Ticket(UUID id, Customer customer, Instant createdAt, String description, TicketPriority priority) {
        this.id = id;
        this.customer = customer;
        this.createdAt = createdAt;
        this.description = description;
        this.priority = priority;
        this.status = TicketStatus.RECEIVED;
    }
}

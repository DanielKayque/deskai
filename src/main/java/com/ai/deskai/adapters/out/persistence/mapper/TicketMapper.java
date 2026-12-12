package com.ai.deskai.adapters.out.persistence.mapper;

import com.ai.deskai.adapters.out.persistence.entity.CustomerEntity;
import com.ai.deskai.adapters.out.persistence.entity.TicketEntity;
import com.ai.deskai.domain.model.Ticket;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class TicketMapper {

    public TicketEntity toEntity(Ticket ticket) {
        CustomerEntity customer = ticket.getCustomerId() != null
                ? CustomerEntity.builder().id(ticket.getCustomerId()).build()
                : null;

        return TicketEntity.builder()
                .id(ticket.getId())
                .customer(customer)
                .createdAt(ticket.getCreatedAt())
                .description(ticket.getDescription())
                .priority(ticket.getPriority())
                .status(ticket.getStatus())
                .updatedAt(ticket.getCreatedAt() != null ? ticket.getCreatedAt() : Instant.now())
                .idempotencyKey(ticket.getIdempotencyKey())
                .requestHash(ticket.getRequestHash())
                .build();
    }

    public Ticket toDomain(TicketEntity ticket) {
        return new Ticket(
                ticket.getId(),
                ticket.getCustomer() != null ? ticket.getCustomer().getId() : null,
                ticket.getCreatedAt(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getRequestHash(),
                ticket.getIdempotencyKey()
        );
    }
}

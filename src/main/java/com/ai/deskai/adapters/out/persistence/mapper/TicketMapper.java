package com.ai.deskai.adapters.out.persistence.mapper;

import com.ai.deskai.adapters.out.persistence.entity.UserEntity;
import com.ai.deskai.adapters.out.persistence.entity.TicketEntity;
import com.ai.deskai.domain.model.Ticket;
import org.springframework.stereotype.Component;


@Component
public class TicketMapper {

    public TicketEntity toEntity(Ticket ticket) {
        UserEntity user = ticket.getUserId() != null
                ? UserEntity.builder().id(ticket.getUserId()).build()
                : null;

        return TicketEntity.builder()
                .id(ticket.getId())
                .user(user)
                .title(ticket.getTitle())
                .createdAt(ticket.getCreatedAt())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .idempotencyKey(ticket.getIdempotencyKey())
                .requestHash(ticket.getRequestHash())
                .build();
    }

    public Ticket toDomain(TicketEntity ticket) {
        return new Ticket(
                ticket.getId(),
                ticket.getUser() != null ? ticket.getUser().getId() : null,
                ticket.getTitle(),
                ticket.getCreatedAt(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getRequestHash(),
                ticket.getIdempotencyKey()
        );
    }
}

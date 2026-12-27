package com.ai.deskai.domain.repository;

import com.ai.deskai.domain.model.Ticket;

import java.util.Optional;
import java.util.UUID;

public interface TicketRepository {

    Optional<Ticket> findByIdempotencyKey(UUID idempotencyKey);

    Ticket save(Ticket ticket);
}

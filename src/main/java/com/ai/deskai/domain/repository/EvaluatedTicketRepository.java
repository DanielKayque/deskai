package com.ai.deskai.domain.repository;

import com.ai.deskai.domain.model.EvaluatedTicket;

import java.util.Optional;
import java.util.UUID;

public interface EvaluatedTicketRepository {

    void save(EvaluatedTicket ticket);

    Optional<EvaluatedTicket> findByTicketId(UUID ticketId);
}

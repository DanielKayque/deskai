package com.ai.deskai.adapters.out.persistence;

import com.ai.deskai.adapters.out.persistence.entity.EvaluatedTicketsEntity;
import com.ai.deskai.adapters.out.persistence.mapper.EvaluatedTicketMapper;
import com.ai.deskai.adapters.out.persistence.repository.JpaEvaluatedTicketRepository;
import com.ai.deskai.domain.model.EvaluatedTicket;
import com.ai.deskai.domain.repository.EvaluatedTicketRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class EvaluatedTicketRepositoryAdapter implements EvaluatedTicketRepository {

    private final EvaluatedTicketMapper mapper;
    private final JpaEvaluatedTicketRepository repository;

    public EvaluatedTicketRepositoryAdapter(EvaluatedTicketMapper mapper, JpaEvaluatedTicketRepository repository) {
        this.mapper = mapper;
        this.repository = repository;
    }

    @Override
    public void save(EvaluatedTicket ticket) {
        EvaluatedTicketsEntity entity = mapper.toEntity(ticket);
        repository.save(entity);
    }

    @Override
    public Optional<EvaluatedTicket> findByTicketId(UUID ticketId) {
        Optional<EvaluatedTicketsEntity> ticketsEntity = repository.findByTicketId(ticketId);

        return ticketsEntity.map(mapper::toDomain);
    }
}

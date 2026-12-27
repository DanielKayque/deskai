package com.ai.deskai.adapters.out.persistence;

import com.ai.deskai.adapters.out.persistence.entity.TicketEntity;
import com.ai.deskai.adapters.out.persistence.mapper.TicketMapper;
import com.ai.deskai.adapters.out.persistence.repository.JpaTicketCustomerRepository;
import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.domain.repository.TicketRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class TicketRepositoryAdapter implements TicketRepository {
    private final JpaTicketCustomerRepository repository;
    private final TicketMapper mapper;

    public TicketRepositoryAdapter(JpaTicketCustomerRepository repository, TicketMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Ticket> findByUserIdAndIdempotencyKey(UUID userId, UUID idempotencyKey) {
        Optional<TicketEntity> entity = repository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);

            return entity.map(mapper::toDomain);
    }

    @Override
    public Ticket save(Ticket ticket) {
        TicketEntity entity = mapper.toEntity(ticket);
        TicketEntity saved = repository.save(entity);

        return  mapper.toDomain(saved);
    }

    @Override
    public Optional<Ticket> findById(UUID id) {
        Optional<TicketEntity> entity = repository.findById(id);

        return entity.map(mapper::toDomain);
    }
}

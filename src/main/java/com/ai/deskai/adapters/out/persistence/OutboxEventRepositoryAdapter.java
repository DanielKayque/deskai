package com.ai.deskai.adapters.out.persistence;

import com.ai.deskai.adapters.out.persistence.entity.OutboxEventEntity;
import com.ai.deskai.adapters.out.persistence.mapper.OutboxEventMapper;
import com.ai.deskai.adapters.out.persistence.repository.JpaOutboxEventRepository;
import com.ai.deskai.domain.model.OutboxEvent;
import com.ai.deskai.domain.repository.OutboxEventRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OutboxEventRepositoryAdapter implements OutboxEventRepository {
    private final JpaOutboxEventRepository repository;
    private final OutboxEventMapper mapper;

    public OutboxEventRepositoryAdapter(JpaOutboxEventRepository repository, OutboxEventMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void save(OutboxEvent outboxEvent) {
        OutboxEventEntity entity = mapper.toEntity(outboxEvent);
        repository.save(entity);
    }

    @Override
    public List<OutboxEvent> lockPendingBatch(int maxAttempts, int limit) {
        var entities = repository.lockPendingBatch(maxAttempts, limit);

        return entities.stream().map(mapper::toDomain).toList();
    }
}

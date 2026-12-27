package com.ai.deskai.adapters.out.persistence.mapper;

import com.ai.deskai.adapters.out.persistence.entity.OutboxEventEntity;
import com.ai.deskai.domain.model.OutboxEvent;
import org.springframework.stereotype.Component;

@Component
public class OutboxEventMapper {

    public OutboxEventEntity toEntity(OutboxEvent outboxEvent) {
        return OutboxEventEntity.builder()
                .id(outboxEvent.getId())
                .aggregateId(outboxEvent.getAggregateId())
                .payload(outboxEvent.getPayload())
                .createdAt(outboxEvent.getCreatedAt())
                .publishedAt(outboxEvent.getPublishedAt())
                .attempts(outboxEvent.getAttempts())
                .eventType(outboxEvent.getEventType())
                .build();
    }

    public OutboxEvent toDomain(OutboxEventEntity entity) {
        return new OutboxEvent(
                entity.getId(),
                entity.getAggregateId(),
                entity.getPayload(),
                entity.getCreatedAt(),
                entity.getPublishedAt(),
                entity.getAttempts(),
                entity.getEventType()
        );
    }
}

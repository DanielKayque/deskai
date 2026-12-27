package com.ai.deskai.domain.repository;

import com.ai.deskai.domain.model.OutboxEvent;

import java.util.List;

public interface OutboxEventRepository {

    void save(OutboxEvent outboxEvent);

    List<OutboxEvent> lockPendingBatch(int maxAttempts, int limit);
}

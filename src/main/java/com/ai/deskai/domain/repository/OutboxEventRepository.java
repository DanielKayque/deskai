package com.ai.deskai.domain.repository;

import com.ai.deskai.domain.model.OutboxEvent;

public interface OutboxEventRepository {

    void save(OutboxEvent outboxEvent);

}

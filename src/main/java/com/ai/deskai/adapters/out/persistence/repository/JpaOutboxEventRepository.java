package com.ai.deskai.adapters.out.persistence.repository;

import com.ai.deskai.adapters.out.persistence.entity.OutboxEventEntity;
import com.ai.deskai.domain.model.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaOutboxEventRepository extends JpaRepository<OutboxEventEntity, UUID> {

}

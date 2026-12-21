package com.ai.deskai.adapters.out.persistence.repository;

import com.ai.deskai.adapters.out.persistence.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaOutboxEventRepository extends JpaRepository<OutboxEventEntity, UUID> {

    @Query(value = """
        SELECT * FROM outbox_events
        WHERE published_at IS NULL AND attempts < :maxAttempts
        ORDER BY created_at
        LIMIT :limit
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<OutboxEventEntity> lockPendingBatch(
            @Param("maxAttempts") int maxAttempts,
            @Param("limit") int limit
    );
}

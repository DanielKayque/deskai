package com.ai.deskai.features.usecase.outbox;

import com.ai.deskai.domain.model.OutboxEvent;
import com.ai.deskai.domain.repository.OutboxEventRepository;
import com.ai.deskai.features.port.out.EventPublishException;
import com.ai.deskai.features.port.out.EventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PublishOutboxEventUseCase {

    private final OutboxEventRepository repository;
    private final EventPublisher publisher;
    private final int batchSize;
    private final int maxAttempts;

    public PublishOutboxEventUseCase(
            OutboxEventRepository repository,
            EventPublisher publisher,
            @Value("${app.outbox.batch-size}") int batchSize,
            @Value("${app.outbox.max-attempts}") int maxAttempts)
    {
        this.repository = repository;
        this.publisher = publisher;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
    }

    @Transactional
    public void publishPendingBatch(
    ) {
        var items = repository.lockPendingBatch(maxAttempts, batchSize);

        for (OutboxEvent item : items) {
            try {
                publisher.publish(item);
                item.markAsPublished();

                repository.save(item);
            } catch (EventPublishException ex) {
                item.incrementAttempts();

                repository.save(item);
                log.warn("Erro ao publicar evento {} , tentativa: {}", item.getId(), item.getAttempts(), ex);
                break;
            }
        }
    }
}

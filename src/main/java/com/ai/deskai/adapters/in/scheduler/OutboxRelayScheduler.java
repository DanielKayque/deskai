package com.ai.deskai.adapters.in.scheduler;

import com.ai.deskai.features.usecase.outbox.PublishOutboxEventUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.outbox.relay.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxRelayScheduler {

    private final PublishOutboxEventUseCase useCase;

    public OutboxRelayScheduler(PublishOutboxEventUseCase useCase) {
        this.useCase = useCase;
    }

    @Scheduled(fixedDelayString = "${app.outbox.publish-interval}")
    void publishOutboxEvents() {
        try{
            useCase.publishPendingBatch();
        } catch (RuntimeException ex) {
            log.error("Outbox: falha; mensagens seguem pendentes", ex);
        }
    }
}

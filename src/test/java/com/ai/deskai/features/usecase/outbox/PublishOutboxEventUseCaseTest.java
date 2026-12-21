package com.ai.deskai.features.usecase.outbox;

import com.ai.deskai.domain.model.OutboxEvent;
import com.ai.deskai.domain.model.TicketEvent;
import com.ai.deskai.domain.repository.OutboxEventRepository;
import com.ai.deskai.features.port.out.EventPublishException;
import com.ai.deskai.features.port.out.EventPublisher;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class PublishOutboxEventUseCaseTest {

    private static final int BATCH_SIZE = 10;
    private static final int MAX_ATTEMPTS = 3;

    @Mock
    private OutboxEventRepository repository;

    @Mock
    private EventPublisher publisher;

    private PublishOutboxEventUseCase useCase;

    private OutboxEvent first;
    private OutboxEvent second;

    @BeforeEach
    void setUp() {
        // Construído na mão: @InjectMocks não sabe preencher os ints vindos do @Value
        useCase = new PublishOutboxEventUseCase(repository, publisher, BATCH_SIZE, MAX_ATTEMPTS);

        first = pendingEvent();
        second = pendingEvent();
    }

    @Test
    public void shouldPassMaxAttemptsAndBatchSizeToQuery() {
        Mockito.when(repository.lockPendingBatch(MAX_ATTEMPTS, BATCH_SIZE)).thenReturn(List.of());

        useCase.publishPendingBatch();

        // A ordem é (maxAttempts, limit): fácil de inverter sem perceber
        Mockito.verify(repository).lockPendingBatch(MAX_ATTEMPTS, BATCH_SIZE);
        Mockito.verifyNoInteractions(publisher);
    }

    @Test
    public void shouldPublishAndMarkAllEventsWhenBrokerConfirms() {
        Mockito.when(repository.lockPendingBatch(MAX_ATTEMPTS, BATCH_SIZE)).thenReturn(List.of(first, second));

        useCase.publishPendingBatch();

        Mockito.verify(publisher).publish(first);
        Mockito.verify(publisher).publish(second);
        Mockito.verify(repository).save(first);
        Mockito.verify(repository).save(second);

        Assertions.assertNotNull(first.getPublishedAt());
        Assertions.assertNotNull(second.getPublishedAt());
        Assertions.assertEquals(0, first.getAttempts());
        Assertions.assertEquals(0, second.getAttempts());
    }

    @Test
    public void shouldIncrementAttemptsAndStopBatchWhenPublishFails() {
        Mockito.when(repository.lockPendingBatch(MAX_ATTEMPTS, BATCH_SIZE)).thenReturn(List.of(first, second));
        Mockito.doThrow(new EventPublishException(first.getId(), "broker down"))
                .when(publisher).publish(first);

        useCase.publishPendingBatch();

        // O evento que falhou: tentativa contada, não publicado, estado salvo
        Assertions.assertEquals(1, first.getAttempts());
        Assertions.assertNull(first.getPublishedAt());
        Mockito.verify(repository).save(first);

        // O break: o próximo do lote nem é tentado, e não perde tentativa
        Mockito.verify(publisher, Mockito.never()).publish(second);
        Mockito.verify(repository, Mockito.never()).save(second);
        Assertions.assertEquals(0, second.getAttempts());
    }

    @Test
    public void shouldNotSwallowUnexpectedErrors() {
        Mockito.when(repository.lockPendingBatch(MAX_ATTEMPTS, BATCH_SIZE)).thenReturn(List.of(first));
        Mockito.doThrow(new IllegalStateException("bug"))
                .when(publisher).publish(first);

        // Bug não é falha de entrega: precisa explodir (e fazer rollback), não virar attempts++
        Assertions.assertThrows(IllegalStateException.class, () -> useCase.publishPendingBatch());

        Assertions.assertEquals(0, first.getAttempts());
        Mockito.verify(repository, Mockito.never()).save(first);
    }

    private static OutboxEvent pendingEvent() {
        UUID ticketId = UUID.randomUUID();
        return new OutboxEvent(
                UUID.randomUUID(),
                ticketId,
                Map.of("ticketId", ticketId.toString()),
                Instant.now(),
                null,
                0,
                TicketEvent.TICKET_CREATED
        );
    }
}

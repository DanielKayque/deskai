package com.ai.deskai.adapters.out.messaging;

import com.ai.deskai.TestcontainersConfiguration;
import com.ai.deskai.adapters.out.persistence.entity.OutboxEventEntity;
import com.ai.deskai.adapters.out.persistence.repository.JpaOutboxEventRepository;
import com.ai.deskai.domain.model.OutboxEvent;
import com.ai.deskai.domain.model.TicketEvent;
import com.ai.deskai.domain.repository.OutboxEventRepository;
import com.ai.deskai.features.usecase.outbox.PublishOutboxEventUseCase;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Testa o caminho real: Postgres (outbox) → relay → RabbitMQ (fila), com containers de verdade.
 * O scheduler é desligado para o teste controlar quando o relay roda.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "app.outbox.relay.enabled=false",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
class OutboxRelayIntegrationTest {

    private static final long RECEIVE_TIMEOUT_MS = 5_000;

    @Autowired
    private PublishOutboxEventUseCase relay;

    @Autowired
    private OutboxEventRepository outboxRepository;

    @Autowired
    private JpaOutboxEventRepository jpaOutboxRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AmqpAdmin amqpAdmin;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.outbox.max-attempts}")
    private int maxAttempts;

    @BeforeEach
    void cleanState() {
        // Containers são compartilhados entre testes: cada teste começa do zero
        jpaOutboxRepository.deleteAll();
        amqpAdmin.purgeQueue(RabbitTopology.PROCESSING_QUEUE, false);
    }

    @Test
    void shouldPublishTicketCreatedToProcessingQueueAndMarkAsPublished() throws Exception {
        UUID ticketId = UUID.randomUUID();
        OutboxEvent event = pendingEvent(ticketId, TicketEvent.TICKET_CREATED, 0);
        outboxRepository.save(event);

        relay.publishPendingBatch();

        Message message = rabbitTemplate.receive(RabbitTopology.PROCESSING_QUEUE, RECEIVE_TIMEOUT_MS);
        Assertions.assertNotNull(message, "a mensagem deveria ter chegado na fila de processamento");

        // Envelope: os metadados que o consumer vai usar
        MessageProperties props = message.getMessageProperties();
        Assertions.assertEquals(event.getId().toString(), props.getMessageId());
        Assertions.assertEquals(TicketEvent.TICKET_CREATED.name(), props.getType());
        Assertions.assertEquals(ticketId.toString(), props.getHeader("aggregateId"));
        Assertions.assertEquals(MessageProperties.CONTENT_TYPE_JSON, props.getContentType());

        // Corpo: payload thin, só o id do ticket
        Map<?, ?> body = objectMapper.readValue(message.getBody(), Map.class);
        Assertions.assertEquals(Map.of("ticketId", ticketId.toString()), body);

        // Outbox: marcado como publicado, sem tentativa gasta
        OutboxEventEntity stored = jpaOutboxRepository.findById(event.getId()).orElseThrow();
        Assertions.assertNotNull(stored.getPublishedAt());
        Assertions.assertEquals(0, stored.getAttempts());
    }

    @Test
    void shouldNotMarkAsPublishedWhenEventIsUnroutable() {
        // TICKET_EVALUATED ainda não tem binding: o broker dá ack mas devolve a mensagem (mandatory)
        OutboxEvent event = pendingEvent(UUID.randomUUID(), TicketEvent.TICKET_EVALUATED, 0);
        outboxRepository.save(event);

        relay.publishPendingBatch();

        OutboxEventEntity stored = jpaOutboxRepository.findById(event.getId()).orElseThrow();
        Assertions.assertNull(stored.getPublishedAt(), "evento sem rota não pode ser marcado como publicado");
        Assertions.assertEquals(1, stored.getAttempts());
        Assertions.assertNull(rabbitTemplate.receive(RabbitTopology.PROCESSING_QUEUE, 500));
    }

    @Test
    void shouldSkipEventsThatReachedMaxAttempts() {
        OutboxEvent exhausted = pendingEvent(UUID.randomUUID(), TicketEvent.TICKET_CREATED, maxAttempts);
        outboxRepository.save(exhausted);

        relay.publishPendingBatch();

        OutboxEventEntity stored = jpaOutboxRepository.findById(exhausted.getId()).orElseThrow();
        Assertions.assertNull(stored.getPublishedAt());
        Assertions.assertEquals(maxAttempts, stored.getAttempts());
        Assertions.assertNull(rabbitTemplate.receive(RabbitTopology.PROCESSING_QUEUE, 500));
    }

    private static OutboxEvent pendingEvent(UUID ticketId, TicketEvent type, int attempts) {
        return new OutboxEvent(
                UUID.randomUUID(),
                ticketId,
                Map.of("ticketId", ticketId.toString()),
                Instant.now(),
                null,
                attempts,
                type
        );
    }
}

package com.ai.deskai.adapters.out.messaging;

import com.ai.deskai.domain.model.OutboxEvent;
import com.ai.deskai.domain.model.TicketEvent;
import com.ai.deskai.features.port.out.EventPublishException;
import com.ai.deskai.features.port.out.EventPublisher;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Date;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class RabbitPublisher implements EventPublisher {

    private static final Duration CONFIRM_TIMEOUT = Duration.ofSeconds(5);

    private final RabbitTemplate rabbitTemplate;

    public RabbitPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(OutboxEvent event) {
        // 1. Comprovante de envio: liga a resposta assíncrona do broker a ESTA mensagem
        CorrelationData correlation = new CorrelationData(event.getId().toString());

        // 2. Envio: corpo = payload, envelope = metadados do evento
        rabbitTemplate.convertAndSend(
                RabbitTopology.EXCHANGE,
                routingKeyFor(event.getEventType()),
                event.getPayload(),
                message -> {
                    MessageProperties props = message.getMessageProperties();
                    props.setMessageId(event.getId().toString());
                    props.setType(event.getEventType().name());
                    props.setTimestamp(Date.from(event.getCreatedAt()));
                    props.setHeader("aggregateId", event.getAggregateId().toString());
                    props.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                },
                correlation
        );

        // 3. Espera a resposta do broker
        CorrelationData.Confirm confirm = awaitConfirm(event, correlation);

        // 4. O broker aceitou?
        if (!confirm.ack()) {
            throw new EventPublishException(event.getId(),
                    "Broker rejected event %s (nack): %s".formatted(event.getId(), confirm.reason()));
        }

        // 5. Chegou em alguma fila?
        ReturnedMessage returned = correlation.getReturned();
        if (returned != null) {
            throw new EventPublishException(event.getId(),
                    "Event %s was unroutable: exchange=%s, routingKey=%s, reply=%s".formatted(
                            event.getId(), returned.getExchange(), returned.getRoutingKey(), returned.getReplyText()));
        }
    }

    private CorrelationData.Confirm awaitConfirm(OutboxEvent event, CorrelationData correlation) {
        try {
            return correlation.getFuture().get(CONFIRM_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EventPublishException(event.getId(),
                    "Interrupted while waiting for confirm of event " + event.getId(), e);
        } catch (TimeoutException e) {
            throw new EventPublishException(event.getId(),
                    "No confirm within %s for event %s".formatted(CONFIRM_TIMEOUT, event.getId()), e);
        } catch (ExecutionException e) {
            throw new EventPublishException(event.getId(),
                    "Confirm failed for event " + event.getId(), e.getCause());
        }
    }

    // 6. Cada tipo de evento tem sua rota; o switch exaustivo obriga a decidir a rota de eventos novos
    private static String routingKeyFor(TicketEvent type) {
        return switch (type) {
            case TICKET_CREATED -> RabbitTopology.TICKET_CREATED_ROUTING_KEY;
            case TICKET_EVALUATED -> "ticket.evaluated";
            case TICKET_EVALUATION_FAILED -> "ticket.evaluation.failed";
        };
    }
}

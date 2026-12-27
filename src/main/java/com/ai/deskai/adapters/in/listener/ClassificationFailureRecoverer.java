package com.ai.deskai.adapters.in.listener;

import com.ai.deskai.features.usecase.ticket.MarkTicketClassificationFailedUseCase;
import com.ai.deskai.features.usecase.ticket.TicketNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Roda uma única vez, depois que todas as tentativas do retry falharam
 * ({@code spring.rabbitmq.listener.simple.retry.*}). O Spring Boot usa este bean no lugar do recoverer padrão.
 * <p>
 * 1. Grava a avaliação como FAILED, para a falha aparecer no banco.
 * 2. Rejeita a mensagem sem requeue: ela vai para a DLQ com a mensagem original intacta.
 */
@Slf4j
@Component
public class ClassificationFailureRecoverer implements MessageRecoverer {

    /** Header preenchido pelo RabbitPublisher com o id do ticket. */
    private static final String AGGREGATE_ID_HEADER = "aggregateId";

    private final MarkTicketClassificationFailedUseCase markFailed;
    private final MessageRecoverer sendToDlq = new RejectAndDontRequeueRecoverer();

    public ClassificationFailureRecoverer(MarkTicketClassificationFailedUseCase markFailed) {
        this.markFailed = markFailed;
    }

    @Override
    public void recover(Message message, Throwable cause) {
        UUID ticketId = ticketIdFrom(message);

        if (ticketId == null) {
            log.error("Classification failed and message has no '{}' header; sending to DLQ", AGGREGATE_ID_HEADER, cause);
        } else if (hasCause(cause, TicketNotFoundException.class)) {
            // Sem ticket não há o que marcar (e a FK de evaluated_tickets.ticket_id impediria o insert).
            log.error("Ticket {} not found; sending message to DLQ", ticketId, cause);
        } else {
            log.error("Classification of ticket {} failed after all retries; marking as FAILED", ticketId, cause);
            try {
                markFailed.execute(ticketId);
            } catch (RuntimeException e) {
                // Não impede a ida para a DLQ: a mensagem é o registro que não pode se perder.
                log.error("Could not mark ticket {} as FAILED", ticketId, e);
            }
        }

        sendToDlq.recover(message, cause); // lança AmqpRejectAndDontRequeueException → DLX → DLQ
    }

    private static UUID ticketIdFrom(Message message) {
        Object header = message.getMessageProperties().getHeaders().get(AGGREGATE_ID_HEADER);
        if (header == null) {
            return null;
        }
        try {
            return UUID.fromString(header.toString());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** O Spring embrulha a exceção do listener (ListenerExecutionFailedException): procura na cadeia de causas. */
    private static boolean hasCause(Throwable throwable, Class<? extends Throwable> type) {
        for (Throwable t = throwable; t != null; t = t.getCause()) {
            if (type.isInstance(t)) {
                return true;
            }
        }
        return false;
    }
}

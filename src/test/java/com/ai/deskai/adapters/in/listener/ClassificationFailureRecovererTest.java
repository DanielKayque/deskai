package com.ai.deskai.adapters.in.listener;

import com.ai.deskai.features.port.out.ai.PriorityClassificationException;
import com.ai.deskai.features.usecase.ticket.MarkTicketClassificationFailedUseCase;
import com.ai.deskai.features.usecase.ticket.TicketNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Em todos os cenários a mensagem precisa ir para a DLQ: o recoverer padrão (RejectAndDontRequeueRecoverer)
 * faz isso lançando uma AmqpException, que o container traduz em "rejeitar sem requeue".
 */
@ExtendWith(MockitoExtension.class)
public class ClassificationFailureRecovererTest {

    @Mock
    private MarkTicketClassificationFailedUseCase markFailed;

    private ClassificationFailureRecoverer recoverer;
    private final UUID ticketId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        recoverer = new ClassificationFailureRecoverer(markFailed);
    }

    @Test
    public void shouldMarkTicketAsFailedAndSendMessageToDlqWhenAiFailedOnAllAttempts() {
        Throwable cause = wrapped(new PriorityClassificationException("timeout", new RuntimeException()));

        Assertions.assertThrows(AmqpException.class, () -> recoverer.recover(message(ticketId.toString()), cause));

        Mockito.verify(markFailed).execute(ticketId);
    }

    @Test
    public void shouldOnlySendToDlqWhenTicketDoesNotExist() {
        // O Spring embrulha a exceção do listener: o recoverer precisa achar a causa real na cadeia.
        Throwable cause = wrapped(wrapped(new TicketNotFoundException(ticketId)));

        Assertions.assertThrows(AmqpException.class, () -> recoverer.recover(message(ticketId.toString()), cause));

        Mockito.verifyNoInteractions(markFailed);   // a FK de evaluated_tickets.ticket_id impediria o insert
    }

    @Test
    public void shouldOnlySendToDlqWhenAggregateIdHeaderIsMissing() {
        Throwable cause = wrapped(new PriorityClassificationException("timeout", new RuntimeException()));

        Assertions.assertThrows(AmqpException.class, () -> recoverer.recover(message(null), cause));

        Mockito.verifyNoInteractions(markFailed);
    }

    @Test
    public void shouldOnlySendToDlqWhenAggregateIdHeaderIsNotAUuid() {
        Throwable cause = wrapped(new PriorityClassificationException("timeout", new RuntimeException()));

        Assertions.assertThrows(AmqpException.class, () -> recoverer.recover(message("not-a-uuid"), cause));

        Mockito.verifyNoInteractions(markFailed);
    }

    @Test
    public void shouldStillSendToDlqWhenMarkingAsFailedFails() {
        Throwable cause = wrapped(new PriorityClassificationException("timeout", new RuntimeException()));
        Mockito.doThrow(new RuntimeException("database down")).when(markFailed).execute(ticketId);

        // A mensagem é o registro que não pode se perder: a falha ao gravar FAILED não pode impedir a DLQ.
        Assertions.assertThrows(AmqpException.class, () -> recoverer.recover(message(ticketId.toString()), cause));

        Mockito.verify(markFailed).execute(ticketId);
    }

    private static Message message(String aggregateId) {
        MessageProperties properties = new MessageProperties();
        if (aggregateId != null) {
            properties.setHeader("aggregateId", aggregateId);
        }
        return new Message("{\"ticketId\":\"x\"}".getBytes(StandardCharsets.UTF_8), properties);
    }

    /** Simula o embrulho que o Spring faz (ListenerExecutionFailedException) sem depender da classe dele. */
    private static Throwable wrapped(Throwable cause) {
        return new RuntimeException("Listener method threw exception", cause);
    }
}

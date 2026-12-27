package com.ai.deskai.adapters.in.listener;

import com.ai.deskai.adapters.out.messaging.RabbitTopology;
import com.ai.deskai.features.usecase.ticket.ClassifyTicketUseCase;
import com.ai.deskai.features.usecase.ticket.TicketCreatedEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Só delega. Não captura exceções: é a exceção saindo daqui que aciona o retry e, no fim, o
 * {@link ClassificationFailureRecoverer} (FAILED + DLQ). Um catch aqui faria o ack e apagaria a mensagem.
 */
@Component
public class EvaluatedTicketListener {

    private final ClassifyTicketUseCase useCase;

    public EvaluatedTicketListener(ClassifyTicketUseCase useCase) {
        this.useCase = useCase;
    }

    @RabbitListener(queues = RabbitTopology.PROCESSING_QUEUE)
    public void listen(TicketCreatedEvent event) {
        useCase.execute(event);
    }
}

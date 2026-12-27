package com.ai.deskai.features.usecase.ticket;

import com.ai.deskai.domain.model.EvaluatedTicket;
import com.ai.deskai.domain.model.EvaluationStatus;
import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.domain.repository.EvaluatedTicketRepository;
import com.ai.deskai.domain.repository.TicketRepository;
import com.ai.deskai.features.port.out.ai.PriorityClassification;
import com.ai.deskai.features.port.out.ai.TicketPriorityClassifier;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Classifica a prioridade de um ticket recém-criado com a IA.
 * <p>
 * Não captura falhas: se a IA falhar, a exceção sobe até o listener, que tenta de novo (retry do Spring AMQP).
 * Só depois da última tentativa a avaliação é marcada como FAILED, pelo {@link MarkTicketClassificationFailedUseCase}.
 * <p>
 * Sem {@code @Transactional} de propósito: a chamada à IA leva segundos e não pode prender uma conexão do banco.
 */
@Service
public class ClassifyTicketUseCase {

    private final TicketPriorityClassifier classifier;
    private final TicketRepository ticketRepository;
    private final EvaluatedTicketRepository evaluatedTicketRepository;

    public ClassifyTicketUseCase(TicketPriorityClassifier classifier,
                                 TicketRepository ticketRepository,
                                 EvaluatedTicketRepository evaluatedTicketRepository) {
        this.classifier = classifier;
        this.ticketRepository = ticketRepository;
        this.evaluatedTicketRepository = evaluatedTicketRepository;
    }

    /**
     * @throws TicketNotFoundException se o ticket não existir (erro definitivo)
     * @throws com.ai.deskai.features.port.out.ai.PriorityClassificationException se a IA falhar
     */
    public void execute(TicketCreatedEvent event) {
        Ticket ticket = ticketRepository.findById(event.ticketId())
                .orElseThrow(() -> new TicketNotFoundException(event.ticketId()));

        Optional<EvaluatedTicket> existing = evaluatedTicketRepository.findByTicketId(ticket.getId());

        if (existing.isPresent() && isFinished(existing.get().getStatus())) {
            return;
        }

        PriorityClassification classification = classifier.evaluate(ticket);

        // Reaproveita o id de uma avaliação PROCESSING/FAILED: ticket_id é UNIQUE, um id novo quebraria a constraint.
        UUID evaluationId = existing.map(EvaluatedTicket::getId).orElseGet(UUID::randomUUID);

        evaluatedTicketRepository.save(new EvaluatedTicket(
                evaluationId,
                ticket.getId(),
                Instant.now(),
                classification.aiPriority(),
                classification.aiJustification(),
                classification.aiModel(),
                null,
                null,
                null,
                null,
                EvaluationStatus.CLASSIFIED
        ));
    }

    /**
     * Switch exaustivo: um status novo no enum não compila até alguém decidir se ele encerra a classificação.
     */
    static boolean isFinished(EvaluationStatus status) {
        return switch (status) {
            case CLASSIFIED, REVIEWED, REVIEW_REQUIRED -> true;
            case PROCESSING, FAILED -> false;
        };
    }
}

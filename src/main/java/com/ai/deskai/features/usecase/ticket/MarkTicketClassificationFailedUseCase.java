package com.ai.deskai.features.usecase.ticket;

import com.ai.deskai.domain.model.EvaluatedTicket;
import com.ai.deskai.domain.model.EvaluationStatus;
import com.ai.deskai.domain.repository.EvaluatedTicketRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Registra que a classificação de um ticket falhou depois de esgotadas as tentativas.
 * <p>
 * Chamado só pelo recoverer do listener, nunca a cada tentativa: uma falha temporária que se resolve na
 * segunda tentativa não deve deixar rastro de FAILED.
 */
@Service
public class MarkTicketClassificationFailedUseCase {

    private final EvaluatedTicketRepository evaluatedTicketRepository;

    public MarkTicketClassificationFailedUseCase(EvaluatedTicketRepository evaluatedTicketRepository) {
        this.evaluatedTicketRepository = evaluatedTicketRepository;
    }

    public void execute(UUID ticketId) {
        Optional<EvaluatedTicket> existing = evaluatedTicketRepository.findByTicketId(ticketId);

        if (existing.isPresent() && ClassifyTicketUseCase.isFinished(existing.get().getStatus())) {
            return; // outra entrega já classificou o ticket: não sobrescreve um resultado válido
        }

        // Reaproveita o id existente: ticket_id é UNIQUE.
        UUID evaluationId = existing.map(EvaluatedTicket::getId).orElseGet(UUID::randomUUID);

        evaluatedTicketRepository.save(new EvaluatedTicket(
                evaluationId,
                ticketId,
                Instant.now(),
                null,
                null,
                null,   // nenhum modelo respondeu: ai_model fica nulo
                null,
                null,
                null,
                null,
                EvaluationStatus.FAILED
        ));
    }
}

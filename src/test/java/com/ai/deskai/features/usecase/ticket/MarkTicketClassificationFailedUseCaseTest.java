package com.ai.deskai.features.usecase.ticket;

import com.ai.deskai.domain.model.EvaluatedTicket;
import com.ai.deskai.domain.model.EvaluationStatus;
import com.ai.deskai.domain.model.TicketPriority;
import com.ai.deskai.domain.repository.EvaluatedTicketRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class MarkTicketClassificationFailedUseCaseTest {

    @InjectMocks
    private MarkTicketClassificationFailedUseCase useCase;

    @Mock
    private EvaluatedTicketRepository evaluatedTicketRepository;

    private final UUID ticketId = UUID.randomUUID();

    @Test
    public void shouldSaveFailedEvaluationWithoutAiDataWhenTicketWasNeverEvaluated() {
        Mockito.when(evaluatedTicketRepository.findByTicketId(ticketId)).thenReturn(Optional.empty());

        useCase.execute(ticketId);

        EvaluatedTicket saved = capturedSave();
        Assertions.assertNotNull(saved.getId());
        Assertions.assertEquals(ticketId, saved.getTicketId());
        Assertions.assertEquals(EvaluationStatus.FAILED, saved.getStatus());
        Assertions.assertNull(saved.getAiPriority());
        Assertions.assertNull(saved.getAiJustification());
        Assertions.assertNull(saved.getAiModel());   // nenhum modelo respondeu (V5 permite nulo)
        Assertions.assertNotNull(saved.getEvaluatedAt());
    }

    @ParameterizedTest
    @EnumSource(value = EvaluationStatus.class, names = {"PROCESSING", "FAILED"})
    public void shouldReuseEvaluationIdWhenEvaluationIsNotFinished(EvaluationStatus status) {
        UUID existingId = UUID.randomUUID();
        Mockito.when(evaluatedTicketRepository.findByTicketId(ticketId))
                .thenReturn(Optional.of(evaluation(existingId, status)));

        useCase.execute(ticketId);

        EvaluatedTicket saved = capturedSave();
        Assertions.assertEquals(existingId, saved.getId());   // id novo violaria o UNIQUE em ticket_id
        Assertions.assertEquals(EvaluationStatus.FAILED, saved.getStatus());
    }

    @ParameterizedTest
    @EnumSource(value = EvaluationStatus.class, names = {"CLASSIFIED", "REVIEWED", "REVIEW_REQUIRED"})
    public void shouldNotOverwriteFinishedEvaluation(EvaluationStatus status) {
        Mockito.when(evaluatedTicketRepository.findByTicketId(ticketId))
                .thenReturn(Optional.of(evaluation(UUID.randomUUID(), status)));

        useCase.execute(ticketId);

        Mockito.verify(evaluatedTicketRepository, Mockito.never()).save(Mockito.any());
    }

    private EvaluatedTicket capturedSave() {
        ArgumentCaptor<EvaluatedTicket> captor = ArgumentCaptor.forClass(EvaluatedTicket.class);
        Mockito.verify(evaluatedTicketRepository).save(captor.capture());
        return captor.getValue();
    }

    private EvaluatedTicket evaluation(UUID id, EvaluationStatus status) {
        return new EvaluatedTicket(id, ticketId, Instant.now(), TicketPriority.HIGH, "justificativa", "gpt-test",
                null, null, null, null, status);
    }
}

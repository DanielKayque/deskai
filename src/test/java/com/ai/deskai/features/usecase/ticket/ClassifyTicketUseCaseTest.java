package com.ai.deskai.features.usecase.ticket;

import com.ai.deskai.domain.model.EvaluatedTicket;
import com.ai.deskai.domain.model.EvaluationStatus;
import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.domain.model.TicketPriority;
import com.ai.deskai.domain.repository.EvaluatedTicketRepository;
import com.ai.deskai.domain.repository.TicketRepository;
import com.ai.deskai.features.port.out.ai.PriorityClassification;
import com.ai.deskai.features.port.out.ai.PriorityClassificationException;
import com.ai.deskai.features.port.out.ai.TicketPriorityClassifier;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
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
public class ClassifyTicketUseCaseTest {

    @InjectMocks
    private ClassifyTicketUseCase useCase;

    @Mock
    private TicketPriorityClassifier classifier;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private EvaluatedTicketRepository evaluatedTicketRepository;

    private Ticket ticket;
    private TicketCreatedEvent event;

    @BeforeEach
    void setUp() {
        ticket = new Ticket(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Sistema de vendas fora do ar",
                Instant.now(),
                "Desde as 9h ninguém consegue emitir nota fiscal",
                "hash",
                UUID.randomUUID()
        );
        event = new TicketCreatedEvent(ticket.getId());
    }

    @Test
    public void shouldThrowTicketNotFoundWithoutCallingAiWhenTicketDoesNotExist() {
        Mockito.when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.empty());

        TicketNotFoundException ex = Assertions.assertThrows(TicketNotFoundException.class, () -> useCase.execute(event));

        Assertions.assertEquals(ticket.getId(), ex.getTicketId());
        Mockito.verifyNoInteractions(classifier, evaluatedTicketRepository);
    }

    @Test
    public void shouldSaveClassifiedEvaluationWhenTicketWasNeverEvaluated() {
        Mockito.when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));
        Mockito.when(evaluatedTicketRepository.findByTicketId(ticket.getId())).thenReturn(Optional.empty());
        Mockito.when(classifier.evaluate(ticket)).thenReturn(
                new PriorityClassification(TicketPriority.CRITICAL, "Emissão de nota parada para todos", "gpt-test"));

        useCase.execute(event);

        EvaluatedTicket saved = capturedSave();
        Assertions.assertNotNull(saved.getId());
        Assertions.assertEquals(ticket.getId(), saved.getTicketId());
        Assertions.assertEquals(EvaluationStatus.CLASSIFIED, saved.getStatus());
        Assertions.assertEquals(TicketPriority.CRITICAL, saved.getAiPriority());
        Assertions.assertEquals("Emissão de nota parada para todos", saved.getAiJustification());
        Assertions.assertEquals("gpt-test", saved.getAiModel());
        Assertions.assertNotNull(saved.getEvaluatedAt());
        Assertions.assertNull(saved.getFinalPriority());   // revisão humana ainda não aconteceu
        Assertions.assertNull(saved.getReviewedBy());
    }

    @ParameterizedTest
    @EnumSource(value = EvaluationStatus.class, names = {"CLASSIFIED", "REVIEWED", "REVIEW_REQUIRED"})
    public void shouldIgnoreDuplicateMessageWhenEvaluationIsFinished(EvaluationStatus status) {
        Mockito.when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));
        Mockito.when(evaluatedTicketRepository.findByTicketId(ticket.getId()))
                .thenReturn(Optional.of(evaluation(UUID.randomUUID(), status)));

        useCase.execute(event);

        Mockito.verifyNoInteractions(classifier);   // não paga uma segunda chamada à IA
        Mockito.verify(evaluatedTicketRepository, Mockito.never()).save(Mockito.any());
    }

    @ParameterizedTest
    @EnumSource(value = EvaluationStatus.class, names = {"PROCESSING", "FAILED"})
    public void shouldReclassifyReusingEvaluationIdWhenEvaluationIsNotFinished(EvaluationStatus status) {
        UUID existingId = UUID.randomUUID();
        Mockito.when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));
        Mockito.when(evaluatedTicketRepository.findByTicketId(ticket.getId()))
                .thenReturn(Optional.of(evaluation(existingId, status)));
        Mockito.when(classifier.evaluate(ticket))
                .thenReturn(new PriorityClassification(TicketPriority.LOW, "Dúvida sem impacto", "gpt-test"));

        useCase.execute(event);

        EvaluatedTicket saved = capturedSave();
        Assertions.assertEquals(existingId, saved.getId());   // id novo violaria o UNIQUE em ticket_id
        Assertions.assertEquals(EvaluationStatus.CLASSIFIED, saved.getStatus());
    }

    @Test
    public void shouldPropagateAiFailureWithoutSavingSoTheListenerCanRetry() {
        PriorityClassificationException failure = new PriorityClassificationException("timeout", new RuntimeException());
        Mockito.when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));
        Mockito.when(evaluatedTicketRepository.findByTicketId(ticket.getId())).thenReturn(Optional.empty());
        Mockito.when(classifier.evaluate(ticket)).thenThrow(failure);

        PriorityClassificationException ex =
                Assertions.assertThrows(PriorityClassificationException.class, () -> useCase.execute(event));

        Assertions.assertSame(failure, ex);
        Mockito.verify(evaluatedTicketRepository, Mockito.never()).save(Mockito.any());   // FAILED só no recoverer
    }

    @ParameterizedTest
    @EnumSource(EvaluationStatus.class)
    public void shouldDefineWhetherEveryStatusFinishesTheClassification(EvaluationStatus status) {
        boolean expected = switch (status) {
            case CLASSIFIED, REVIEWED, REVIEW_REQUIRED -> true;
            case PROCESSING, FAILED -> false;
        };

        Assertions.assertEquals(expected, ClassifyTicketUseCase.isFinished(status));
    }

    private EvaluatedTicket capturedSave() {
        ArgumentCaptor<EvaluatedTicket> captor = ArgumentCaptor.forClass(EvaluatedTicket.class);
        Mockito.verify(evaluatedTicketRepository).save(captor.capture());
        return captor.getValue();
    }

    private EvaluatedTicket evaluation(UUID id, EvaluationStatus status) {
        return new EvaluatedTicket(id, ticket.getId(), Instant.now(), null, null, null, null, null, null, null, status);
    }
}
